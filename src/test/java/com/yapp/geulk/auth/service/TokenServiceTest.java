package com.yapp.geulk.auth.service;

import com.yapp.geulk.auth.domain.RefreshToken;
import com.yapp.geulk.auth.dto.response.TokenResponse;
import com.yapp.geulk.auth.repository.RefreshTokenRepository;
import com.yapp.geulk.auth.support.AccessTokenProvider;
import com.yapp.geulk.auth.support.RefreshTokenProvider;
import com.yapp.geulk.global.common.KoreanTime;
import com.yapp.geulk.global.error.RestApiException;
import com.yapp.geulk.global.properties.JwtProperties;
import com.yapp.geulk.member.domain.Member;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.test.util.ReflectionTestUtils;

import static com.yapp.geulk.global.error.ErrorCode.AUTH_INVALID_REFRESH_TOKEN;
import static java.time.ZoneOffset.UTC;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class TokenServiceTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 30, 12, 0);

    @Mock
    private RefreshTokenRepository refreshTokenRepository;

    @Mock
    private AccessTokenProvider accessTokenProvider;

    private final RefreshTokenProvider refreshTokenProvider = new RefreshTokenProvider();

    private Member member;
    private TokenService tokenService;

    @BeforeEach
    void setUp() {
        member = Member.create(NOW);
        ReflectionTestUtils.setField(member, "id", 1L);

        Clock clock = Clock.fixed(Instant.parse("2026-12-30T03:00:00Z"), UTC);
        tokenService = new TokenService(
                refreshTokenRepository,
                accessTokenProvider,
                refreshTokenProvider,
                new JwtProperties("secret", Duration.ofHours(1), Duration.ofDays(30)),
                new KoreanTime(clock)
        );
    }

    @Test
    @DisplayName("refresh 토큰은 해시로만 저장하고 30일 뒤에 만료된다")
    void issueTokens() {
        given(accessTokenProvider.createAccessToken(1L)).willReturn("access");

        TokenResponse response = tokenService.issueTokens(member);

        ArgumentCaptor<RefreshToken> captor = ArgumentCaptor.forClass(RefreshToken.class);
        then(refreshTokenRepository).should().save(captor.capture());
        RefreshToken savedRefreshToken = captor.getValue();
        assertThat(response.accessToken()).isEqualTo("access");
        assertThat(savedRefreshToken.getMember()).isSameAs(member);
        assertThat(savedRefreshToken.getTokenHash())
                .isEqualTo(refreshTokenProvider.hashRefreshToken(response.refreshToken()))
                .isNotEqualTo(response.refreshToken());
        assertThat(savedRefreshToken.getExpiresAt()).isEqualTo(NOW.plusDays(30));
    }

    @Test
    @DisplayName("재발급하면 토큰이 바뀌고 만료 시각이 지금부터 30일로 늘어난다")
    void rotateTokens() {
        RefreshToken savedRefreshToken = givenSavedRefreshToken(NOW.plusSeconds(1));
        given(accessTokenProvider.createAccessToken(1L)).willReturn("access");

        TokenResponse response = tokenService.rotateTokens("old");

        assertThat(response.accessToken()).isEqualTo("access");
        assertThat(response.refreshToken()).isNotEqualTo("old");
        assertThat(savedRefreshToken.getTokenHash())
                .isEqualTo(refreshTokenProvider.hashRefreshToken(response.refreshToken()));
        assertThat(savedRefreshToken.getExpiresAt()).isEqualTo(NOW.plusDays(30));
    }

    @Test
    @DisplayName("만료 시각이 된 refresh 토큰은 재발급할 수 없다")
    void rotateExpiredToken() {
        RefreshToken savedRefreshToken = givenSavedRefreshToken(NOW);

        assertInvalidRefreshToken();
        assertThat(savedRefreshToken.getTokenHash()).isEqualTo(refreshTokenProvider.hashRefreshToken("old"));
        then(accessTokenProvider).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("없는 refresh 토큰은 재발급할 수 없다")
    void rotateUnknownToken() {
        given(refreshTokenRepository.findByTokenHash(refreshTokenProvider.hashRefreshToken("old")))
                .willReturn(Optional.empty());

        assertInvalidRefreshToken();
    }

    private RefreshToken givenSavedRefreshToken(LocalDateTime expiresAt) {
        RefreshToken savedRefreshToken = RefreshToken.create(
                member,
                refreshTokenProvider.hashRefreshToken("old"),
                expiresAt
        );
        given(refreshTokenRepository.findByTokenHash(refreshTokenProvider.hashRefreshToken("old")))
                .willReturn(Optional.of(savedRefreshToken));
        return savedRefreshToken;
    }

    private void assertInvalidRefreshToken() {
        assertThatThrownBy(() -> tokenService.rotateTokens("old"))
                .isInstanceOf(RestApiException.class)
                .extracting("errorCode")
                .isEqualTo(AUTH_INVALID_REFRESH_TOKEN);
    }
}
