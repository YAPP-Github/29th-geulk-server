package com.yapp.geulk.auth.service;

import com.yapp.geulk.auth.dto.request.LoginRequest;
import com.yapp.geulk.auth.dto.request.ReissueTokenRequest;
import com.yapp.geulk.auth.dto.response.LoginResponse;
import com.yapp.geulk.auth.dto.response.TokenResponse;
import com.yapp.geulk.global.error.ErrorCode;
import com.yapp.geulk.global.error.RestApiException;
import com.yapp.geulk.member.domain.Member;
import com.yapp.geulk.socialaccount.domain.SocialAccount;
import com.yapp.geulk.socialaccount.domain.SocialProvider;
import com.yapp.geulk.socialaccount.infra.SocialTokenVerifier;
import com.yapp.geulk.socialaccount.repository.SocialAccountRepository;
import com.yapp.geulk.socialaccount.service.SocialAccountService;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.test.util.ReflectionTestUtils;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;
import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
class AuthServiceTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 30, 12, 0);
    private static final LoginRequest REQUEST = new LoginRequest(SocialProvider.KAKAO, "id-token");
    private static final TokenResponse TOKENS = TokenResponse.of("access", "refresh");

    @Mock
    private SocialAccountService socialAccountService;

    @Mock
    private TokenService tokenService;

    @Mock
    private SocialAccountRepository socialAccountRepository;

    @Mock
    private SocialTokenVerifier socialTokenVerifier;

    @InjectMocks
    private AuthService authService;

    @Test
    @DisplayName("기존 회원은 새로 가입하지 않고 로그인한다")
    void loginExistingMember() {
        Member member = Member.create(NOW);
        ReflectionTestUtils.setField(member, "onboardedAt", NOW);
        givenVerified();
        given(socialAccountRepository.findByProviderAndProviderUserId(SocialProvider.KAKAO, "100"))
                .willReturn(Optional.of(createAccount(member)));
        given(tokenService.issueTokens(member)).willReturn(TOKENS);

        assertThat(authService.login(REQUEST)).isEqualTo(LoginResponse.of(TOKENS, true));
        then(socialAccountService).should(never()).registerMember(any(), any());
    }

    @Test
    @DisplayName("소셜 계정이 없으면 가입하고, 온보딩 전으로 응답한다")
    void loginNewMember() {
        Member member = Member.create(NOW);
        givenVerified();
        given(socialAccountRepository.findByProviderAndProviderUserId(SocialProvider.KAKAO, "100"))
                .willReturn(Optional.empty());
        given(socialAccountService.registerMember(SocialProvider.KAKAO, "100")).willReturn(member);
        given(tokenService.issueTokens(member)).willReturn(TOKENS);

        assertThat(authService.login(REQUEST)).isEqualTo(LoginResponse.of(TOKENS, false));
    }

    @Test
    @DisplayName("동시에 가입해 충돌하면 먼저 만들어진 회원으로 로그인한다")
    void loginConcurrentSignup() {
        Member member = Member.create(NOW);
        givenVerified();
        given(socialAccountRepository.findByProviderAndProviderUserId(SocialProvider.KAKAO, "100"))
                .willReturn(Optional.empty(), Optional.of(createAccount(member)));
        given(socialAccountService.registerMember(SocialProvider.KAKAO, "100"))
                .willThrow(new DataIntegrityViolationException("duplicate"));
        given(tokenService.issueTokens(member)).willReturn(TOKENS);

        assertThat(authService.login(REQUEST).accessToken()).isEqualTo("access");
    }

    @Test
    @DisplayName("가입 충돌 뒤에도 회원이 없으면 원래 예외를 던진다")
    void loginUnexpectedViolation() {
        DataIntegrityViolationException violation = new DataIntegrityViolationException("other");
        givenVerified();
        given(socialAccountRepository.findByProviderAndProviderUserId(SocialProvider.KAKAO, "100"))
                .willReturn(Optional.empty());
        given(socialAccountService.registerMember(SocialProvider.KAKAO, "100")).willThrow(violation);

        assertThatThrownBy(() -> authService.login(REQUEST)).isSameAs(violation);
        then(tokenService).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("ID 토큰 검증에 실패하면 회원을 조회하지 않는다")
    void loginInvalidToken() {
        given(socialTokenVerifier.verify(SocialProvider.KAKAO, "id-token"))
                .willThrow(new RestApiException(ErrorCode.AUTH_INVALID_SOCIAL_TOKEN));

        assertThatThrownBy(() -> authService.login(REQUEST))
                .isInstanceOf(RestApiException.class)
                .extracting("errorCode")
                .isEqualTo(ErrorCode.AUTH_INVALID_SOCIAL_TOKEN);
        then(socialAccountRepository).shouldHaveNoInteractions();
        then(socialAccountService).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("재발급은 받은 refresh 토큰을 교체한다")
    void reissueToken() {
        given(tokenService.rotateTokens("old")).willReturn(TOKENS);

        assertThat(authService.reissueToken(new ReissueTokenRequest("old"))).isEqualTo(TOKENS);
    }

    private SocialAccount createAccount(Member member) {
        return SocialAccount.create(member, SocialProvider.KAKAO, "100");
    }

    private void givenVerified() {
        given(socialTokenVerifier.verify(SocialProvider.KAKAO, "id-token")).willReturn("100");
    }
}
