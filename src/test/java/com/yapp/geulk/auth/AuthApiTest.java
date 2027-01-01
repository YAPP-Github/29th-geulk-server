package com.yapp.geulk.auth;

import com.jayway.jsonpath.JsonPath;
import com.yapp.fixture.LoginMemberController;
import com.yapp.geulk.TestcontainersConfiguration;
import com.yapp.geulk.auth.support.AccessTokenProvider;
import com.yapp.geulk.global.error.ErrorCode;
import com.yapp.geulk.global.properties.JwtProperties;
import com.yapp.geulk.socialaccount.domain.SocialProvider;
import com.yapp.geulk.socialaccount.infra.SocialTokenVerifier;
import java.time.Clock;
import java.time.Duration;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.security.oauth2.jwt.JwtEncoder;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static com.yapp.geulk.global.error.ErrorCode.AUTH_INVALID_REFRESH_TOKEN;
import static com.yapp.geulk.global.error.ErrorCode.AUTH_UNAUTHORIZED;
import static com.yapp.geulk.global.error.ErrorCode.COMMON_INVALID_REQUEST;
import static com.yapp.geulk.socialaccount.domain.SocialProvider.APPLE;
import static com.yapp.geulk.socialaccount.domain.SocialProvider.KAKAO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.BDDMockito.given;
import static org.springframework.http.HttpHeaders.AUTHORIZATION;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@Tag("integration")
@Import({TestcontainersConfiguration.class, LoginMemberController.class})
@AutoConfigureMockMvc
@SpringBootTest
class AuthApiTest {

    private static final int THREADS = 8;

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JwtEncoder jwtEncoder;

    @Autowired
    private JwtProperties jwtProperties;

    @MockitoBean
    private SocialTokenVerifier socialTokenVerifier;

    private String providerUserId;

    @BeforeEach
    void setUp() {
        providerUserId = UUID.randomUUID().toString();
        given(socialTokenVerifier.verify(any(), anyString())).willAnswer(invocation -> invocation.getArgument(1));
    }

    @Test
    @DisplayName("가입한 뒤 다시 로그인하면 같은 회원이다")
    void loginAgain() throws Exception {
        MockHttpServletResponse signup = login(KAKAO);
        MockHttpServletResponse again = login(KAKAO);

        assertThat(signup.getStatus()).isEqualTo(200);
        assertThat(JsonPath.<Boolean>read(signup.getContentAsString(), "$.onboarded")).isFalse();
        assertThat(findMemberId(again)).isEqualTo(findMemberId(signup));
    }

    @Test
    @DisplayName("사용자 ID가 같아도 공급자가 다르면 다른 회원이다")
    void loginOtherProvider() throws Exception {
        assertThat(findMemberId(login(APPLE))).isNotEqualTo(findMemberId(login(KAKAO)));
    }

    @Test
    @DisplayName("같은 계정으로 동시에 가입해도 회원은 한 명이다")
    void loginConcurrently() throws Exception {
        List<MockHttpServletResponse> responses = callConcurrently(() -> login(KAKAO));

        List<String> memberIds = new ArrayList<>();
        for (MockHttpServletResponse response : responses) {
            assertThat(response.getStatus()).isEqualTo(200);
            memberIds.add(findMemberId(response));
        }
        assertThat(memberIds).hasSize(THREADS).containsOnly(memberIds.getFirst());
    }

    @Test
    @DisplayName("지원하지 않는 공급자나 빈 토큰은 400을 반환한다")
    void loginInvalidRequest() throws Exception {
        assertError(postLogin("NAVER", "token"), COMMON_INVALID_REQUEST);
        assertError(postLogin("KAKAO", " "), COMMON_INVALID_REQUEST);
    }

    @Test
    @DisplayName("재발급하면 이전 refresh 토큰은 쓸 수 없고 새 토큰은 쓸 수 있다")
    void reissue() throws Exception {
        MockHttpServletResponse login = login(KAKAO);

        MockHttpServletResponse reissued = reissue(readRefreshToken(login));

        assertThat(findMemberId(reissued)).isEqualTo(findMemberId(login));
        assertError(reissue(readRefreshToken(login)), AUTH_INVALID_REFRESH_TOKEN);
        assertThat(reissue(readRefreshToken(reissued)).getStatus()).isEqualTo(200);
    }

    @Test
    @DisplayName("다른 기기에서 로그인해도 기존 refresh 토큰을 쓸 수 있다")
    void multipleDevices() throws Exception {
        MockHttpServletResponse first = login(KAKAO);
        login(KAKAO);

        assertThat(reissue(readRefreshToken(first)).getStatus()).isEqualTo(200);
    }

    @Test
    @DisplayName("같은 refresh 토큰으로 동시에 재발급하면 하나만 성공한다")
    void reissueConcurrently() throws Exception {
        String refreshToken = readRefreshToken(login(KAKAO));

        List<MockHttpServletResponse> responses = callConcurrently(() -> reissue(refreshToken));

        assertThat(responses)
                .extracting(MockHttpServletResponse::getStatus)
                .containsOnly(200, 401)
                .containsOnlyOnce(200);
    }

    @Test
    @DisplayName("만료된 access 토큰이 헤더에 있어도 재발급할 수 있다")
    void reissueWithExpiredAccessToken() throws Exception {
        String refreshToken = readRefreshToken(login(KAKAO));

        MockHttpServletResponse response = perform(
                reissueRequest(refreshToken).header(AUTHORIZATION, "Bearer " + createExpiredAccessToken())
        );

        assertThat(response.getStatus()).isEqualTo(200);
    }

    @Test
    @DisplayName("access 토큰이 없거나 잘못되거나 만료되면 401을 반환한다")
    void unauthorized() throws Exception {
        assertError(perform(get("/api/v1/test/login-member")), AUTH_UNAUTHORIZED);
        assertError(getLoginMember("not-a-jwt"), AUTH_UNAUTHORIZED);
        assertError(getLoginMember(createExpiredAccessToken()), AUTH_UNAUTHORIZED);
    }

    private MockHttpServletResponse login(SocialProvider provider) throws Exception {
        return postLogin(provider.name(), providerUserId);
    }

    private MockHttpServletResponse postLogin(
            String provider,
            String idToken
    ) throws Exception {
        return perform(
                post("/api/v1/auth/login")
                        .contentType(APPLICATION_JSON)
                        .content("{\"provider\": \"%s\", \"idToken\": \"%s\"}".formatted(provider, idToken))
        );
    }

    private MockHttpServletResponse reissue(String refreshToken) throws Exception {
        return perform(reissueRequest(refreshToken));
    }

    private MockHttpServletRequestBuilder reissueRequest(String refreshToken) {
        return post("/api/v1/auth/reissue")
                .contentType(APPLICATION_JSON)
                .content("{\"refreshToken\": \"%s\"}".formatted(refreshToken));
    }

    private MockHttpServletResponse getLoginMember(String accessToken) throws Exception {
        return perform(get("/api/v1/test/login-member").header(AUTHORIZATION, "Bearer " + accessToken));
    }

    private MockHttpServletResponse perform(MockHttpServletRequestBuilder request) throws Exception {
        return mockMvc.perform(request).andReturn().getResponse();
    }

    private String findMemberId(MockHttpServletResponse tokenResponse) throws Exception {
        String accessToken = JsonPath.read(tokenResponse.getContentAsString(), "$.accessToken");
        MockHttpServletResponse response = getLoginMember(accessToken);
        assertThat(response.getStatus()).isEqualTo(200);
        return response.getContentAsString();
    }

    private String readRefreshToken(MockHttpServletResponse tokenResponse) throws Exception {
        return JsonPath.read(tokenResponse.getContentAsString(), "$.refreshToken");
    }

    private String createExpiredAccessToken() {
        Clock past = Clock.offset(Clock.systemUTC(), Duration.ofHours(-2));
        return new AccessTokenProvider(jwtEncoder, jwtProperties, past).createAccessToken(1L);
    }

    private void assertError(
            MockHttpServletResponse response,
            ErrorCode errorCode
    ) throws Exception {
        assertThat(response.getStatus()).isEqualTo(errorCode.getStatus().value());
        assertThat(JsonPath.<String>read(response.getContentAsString(), "$.code")).isEqualTo(errorCode.name());
    }

    private List<MockHttpServletResponse> callConcurrently(Callable<MockHttpServletResponse> request) throws Exception {
        try (ExecutorService executor = Executors.newFixedThreadPool(THREADS)) {
            List<MockHttpServletResponse> responses = new ArrayList<>();
            for (Future<MockHttpServletResponse> future : executor.invokeAll(Collections.nCopies(THREADS, request))) {
                responses.add(future.get());
            }
            return responses;
        }
    }
}
