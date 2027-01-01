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
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import static com.yapp.geulk.global.error.ErrorCode.AUTH_INVALID_REFRESH_TOKEN;

@Service
@RequiredArgsConstructor
public class TokenService {

    private final RefreshTokenRepository refreshTokenRepository;

    private final AccessTokenProvider accessTokenProvider;
    private final RefreshTokenProvider refreshTokenProvider;
    private final JwtProperties jwtProperties;
    private final KoreanTime koreanTime;

    @Transactional
    public TokenResponse issueTokens(Member member) {
        String accessToken = accessTokenProvider.createAccessToken(member.getId());
        String refreshToken = refreshTokenProvider.createRefreshToken();

        refreshTokenRepository.save(
                RefreshToken.create(
                        member,
                        refreshTokenProvider.hashRefreshToken(refreshToken),
                        koreanTime.now().plus(jwtProperties.refreshTokenTtl())
                )
        );

        return TokenResponse.of(accessToken, refreshToken);
    }

    @Transactional
    public TokenResponse rotateTokens(String refreshToken) {
        String tokenHash = refreshTokenProvider.hashRefreshToken(refreshToken);
        RefreshToken savedRefreshToken = refreshTokenRepository.findByTokenHash(tokenHash)
                .orElseThrow(() -> new RestApiException(AUTH_INVALID_REFRESH_TOKEN));

        String newRefreshToken = refreshTokenProvider.createRefreshToken();
        LocalDateTime now = koreanTime.now();
        savedRefreshToken.rotate(
                refreshTokenProvider.hashRefreshToken(newRefreshToken),
                now.plus(jwtProperties.refreshTokenTtl()),
                now
        );

        Long memberId = savedRefreshToken.getMember().getId();
        String newAccessToken = accessTokenProvider.createAccessToken(memberId);

        return TokenResponse.of(newAccessToken, newRefreshToken);
    }
}
