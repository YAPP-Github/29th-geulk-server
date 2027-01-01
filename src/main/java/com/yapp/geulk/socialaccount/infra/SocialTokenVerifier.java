package com.yapp.geulk.socialaccount.infra;

import com.nimbusds.jose.jwk.source.JWKSource;
import com.nimbusds.jose.jwk.source.JWKSourceBuilder;
import com.nimbusds.jose.proc.SecurityContext;
import com.nimbusds.jose.util.DefaultResourceRetriever;
import com.yapp.geulk.global.error.RestApiException;
import com.yapp.geulk.global.properties.SocialLoginProperties;
import com.yapp.geulk.socialaccount.domain.SocialProvider;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.oauth2.core.DelegatingOAuth2TokenValidator;
import org.springframework.security.oauth2.core.OAuth2TokenValidator;
import org.springframework.security.oauth2.jwt.BadJwtException;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.security.oauth2.jwt.JwtClaimValidator;
import org.springframework.security.oauth2.jwt.JwtDecoder;
import org.springframework.security.oauth2.jwt.JwtException;
import org.springframework.security.oauth2.jwt.JwtValidators;
import org.springframework.security.oauth2.jwt.NimbusJwtDecoder;
import org.springframework.stereotype.Component;

import static com.nimbusds.jose.jwk.source.JWKSourceBuilder.DEFAULT_HTTP_SIZE_LIMIT;
import static com.yapp.geulk.global.error.ErrorCode.AUTH_INVALID_SOCIAL_TOKEN;
import static com.yapp.geulk.global.error.ErrorCode.AUTH_PROVIDER_UNAVAILABLE;
import static com.yapp.geulk.socialaccount.domain.SocialProvider.APPLE;
import static com.yapp.geulk.socialaccount.domain.SocialProvider.KAKAO;
import static org.springframework.security.oauth2.jwt.JwtClaimNames.AUD;

@Component
public class SocialTokenVerifier {

    private static final Logger log = LoggerFactory.getLogger(SocialTokenVerifier.class);
    private static final int TIMEOUT_MILLIS = 3_000;

    private final Map<SocialProvider, JwtDecoder> decoders;

    public SocialTokenVerifier(SocialLoginProperties properties) {
        decoders = Map.of(
                APPLE, createDecoder(properties.apple()),
                KAKAO, createDecoder(properties.kakao())
        );
    }

    public String verify(
            SocialProvider provider,
            String idToken
    ) {
        try {
            return decoders.get(provider).decode(idToken).getSubject();
        } catch (BadJwtException e) {
            log.warn("소셜 토큰 검증 실패 {} {}", provider, e.getClass().getSimpleName());
            throw new RestApiException(AUTH_INVALID_SOCIAL_TOKEN);
        } catch (JwtException e) {
            log.error("소셜 공개키 조회 실패 {}", provider, e);
            throw new RestApiException(AUTH_PROVIDER_UNAVAILABLE);
        }
    }

    private JwtDecoder createDecoder(SocialLoginProperties.Provider provider) {
        DefaultResourceRetriever keyRetriever = new DefaultResourceRetriever(
                TIMEOUT_MILLIS,
                TIMEOUT_MILLIS,
                DEFAULT_HTTP_SIZE_LIMIT
        );
        JWKSource<SecurityContext> keySource = JWKSourceBuilder.create(provider.jwkSetUrl(), keyRetriever)
                .cache(true)
                .rateLimited(true)
                .build();

        OAuth2TokenValidator<Jwt> issuerValidator = JwtValidators.createDefaultWithIssuer(provider.issuer());
        OAuth2TokenValidator<Jwt> audienceValidator = new JwtClaimValidator<List<String>>(
                AUD,
                audiences -> audiences != null && !Collections.disjoint(audiences, provider.audiences())
        );

        NimbusJwtDecoder decoder = NimbusJwtDecoder.withJwkSource(keySource).build();
        decoder.setJwtValidator(new DelegatingOAuth2TokenValidator<>(issuerValidator, audienceValidator));
        return decoder;
    }
}
