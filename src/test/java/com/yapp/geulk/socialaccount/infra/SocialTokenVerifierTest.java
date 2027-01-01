package com.yapp.geulk.socialaccount.infra;

import com.nimbusds.jose.JOSEException;
import com.nimbusds.jose.JWSHeader;
import com.nimbusds.jose.crypto.RSASSASigner;
import com.nimbusds.jose.jwk.JWKSet;
import com.nimbusds.jose.jwk.RSAKey;
import com.nimbusds.jose.jwk.gen.RSAKeyGenerator;
import com.nimbusds.jwt.JWTClaimsSet;
import com.nimbusds.jwt.SignedJWT;
import com.sun.net.httpserver.HttpServer;
import com.yapp.geulk.global.error.ErrorCode;
import com.yapp.geulk.global.error.RestApiException;
import com.yapp.geulk.global.properties.SocialLoginProperties;
import com.yapp.geulk.global.properties.SocialLoginProperties.Provider;
import java.io.IOException;
import java.net.InetAddress;
import java.net.InetSocketAddress;
import java.net.URI;
import java.net.URL;
import java.time.Duration;
import java.time.Instant;
import java.util.Date;
import java.util.Set;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static com.nimbusds.jose.JWSAlgorithm.RS256;
import static com.yapp.geulk.global.error.ErrorCode.AUTH_INVALID_SOCIAL_TOKEN;
import static com.yapp.geulk.global.error.ErrorCode.AUTH_PROVIDER_UNAVAILABLE;
import static com.yapp.geulk.socialaccount.domain.SocialProvider.APPLE;
import static com.yapp.geulk.socialaccount.domain.SocialProvider.KAKAO;
import static java.nio.charset.StandardCharsets.UTF_8;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class SocialTokenVerifierTest {

    private static final String APPLE_ISSUER = "https://appleid.apple.com";
    private static final String KAKAO_ISSUER = "https://kauth.kakao.com";
    private static final Duration VALID = Duration.ofHours(1);

    private static RSAKey key;
    private static RSAKey otherKey;

    private final AtomicInteger keyRequests = new AtomicInteger();

    private HttpServer keyServer;
    private SocialTokenVerifier verifier;

    @BeforeAll
    static void createKeys() throws JOSEException {
        key = new RSAKeyGenerator(2048).keyID("key").generate();
        otherKey = new RSAKeyGenerator(2048).keyID("key").generate();
    }

    @BeforeEach
    void setUp() throws IOException {
        byte[] keys = new JWKSet(key.toPublicJWK()).toString().getBytes(UTF_8);
        keyServer = HttpServer.create(new InetSocketAddress(InetAddress.getLoopbackAddress(), 0), 0);
        keyServer.createContext("/keys", exchange -> {
            keyRequests.incrementAndGet();
            exchange.sendResponseHeaders(200, keys.length);
            exchange.getResponseBody().write(keys);
            exchange.close();
        });
        keyServer.start();

        URL keyUrl = URI.create("http://127.0.0.1:" + keyServer.getAddress().getPort() + "/keys").toURL();
        verifier = new SocialTokenVerifier(
                new SocialLoginProperties(
                        new Provider(APPLE_ISSUER, keyUrl, Set.of("apple-app")),
                        new Provider(KAKAO_ISSUER, keyUrl, Set.of("kakao-app"))
                )
        );
    }

    @AfterEach
    void tearDown() {
        keyServer.stop(0);
    }

    @Test
    @DisplayName("올바른 ID 토큰이면 공급자의 사용자 ID를 돌려준다")
    void verify() throws JOSEException {
        String apple = createToken(key, "key", APPLE_ISSUER, "apple-app", VALID);
        String kakao = createToken(key, "key", KAKAO_ISSUER, "kakao-app", VALID);

        assertThat(verifier.verify(APPLE, apple)).isEqualTo("100");
        assertThat(verifier.verify(KAKAO, kakao)).isEqualTo("100");
    }

    @Test
    @DisplayName("다른 키로 서명한 토큰은 거절한다")
    void forgedSignature() throws JOSEException {
        assertRejected(createToken(otherKey, "key", KAKAO_ISSUER, "kakao-app", VALID));
    }

    @Test
    @DisplayName("다른 앱에 발급된 토큰은 거절한다")
    void otherAudience() throws JOSEException {
        assertRejected(createToken(key, "key", KAKAO_ISSUER, "other-app", VALID));
    }

    @Test
    @DisplayName("다른 공급자가 발급한 토큰은 거절한다")
    void otherIssuer() throws JOSEException {
        assertRejected(createToken(key, "key", APPLE_ISSUER, "kakao-app", VALID));
    }

    @Test
    @DisplayName("만료된 토큰은 거절한다")
    void expired() throws JOSEException {
        assertRejected(createToken(key, "key", KAKAO_ISSUER, "kakao-app", Duration.ofMinutes(-10)));
    }

    @Test
    @DisplayName("JWT 형식이 아니면 거절한다")
    void malformed() {
        assertRejected("not-a-jwt");
    }

    @Test
    @DisplayName("공개키를 가져오지 못하면 토큰 오류와 구분해 알린다")
    void keyServerDown() throws JOSEException {
        keyServer.stop(0);

        assertFails(createToken(key, "key", KAKAO_ISSUER, "kakao-app", VALID), AUTH_PROVIDER_UNAVAILABLE);
    }

    @Test
    @DisplayName("모르는 키의 토큰이 반복돼도 공개키 요청이 늘지 않고, 정상 토큰은 통과한다")
    void limitKeyRequests() throws JOSEException {
        String unknownKey = createToken(key, "unknown", KAKAO_ISSUER, "kakao-app", VALID);
        for (int i = 0; i < 10; i++) {
            assertThatThrownBy(() -> verifier.verify(KAKAO, unknownKey))
                    .isInstanceOf(RestApiException.class);
        }

        assertThat(keyRequests.get()).isLessThanOrEqualTo(2);
        String valid = createToken(key, "key", KAKAO_ISSUER, "kakao-app", VALID);
        assertThat(verifier.verify(KAKAO, valid)).isEqualTo("100");
    }

    private void assertRejected(String idToken) {
        assertFails(idToken, AUTH_INVALID_SOCIAL_TOKEN);
    }

    private void assertFails(
            String idToken,
            ErrorCode errorCode
    ) {
        assertThatThrownBy(() -> verifier.verify(KAKAO, idToken))
                .isInstanceOf(RestApiException.class)
                .extracting("errorCode")
                .isEqualTo(errorCode);
    }

    private String createToken(
            RSAKey signingKey,
            String keyId,
            String issuer,
            String audience,
            Duration expiresIn
    ) throws JOSEException {
        Instant expiresAt = Instant.now().plus(expiresIn);
        SignedJWT token = new SignedJWT(
                new JWSHeader.Builder(RS256).keyID(keyId).build(),
                new JWTClaimsSet.Builder()
                        .issuer(issuer)
                        .audience(audience)
                        .subject("100")
                        .issueTime(Date.from(expiresAt.minus(Duration.ofHours(2))))
                        .expirationTime(Date.from(expiresAt))
                        .build()
        );
        token.sign(new RSASSASigner(signingKey));
        return token.serialize();
    }
}
