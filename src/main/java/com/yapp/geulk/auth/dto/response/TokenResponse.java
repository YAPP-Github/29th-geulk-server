package com.yapp.geulk.auth.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record TokenResponse(
        @Schema(
                description = "API 요청에 쓰는 토큰. 1시간 유효",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        String accessToken,

        @Schema(
                description = "재발급에 쓰는 토큰. 30일 유효하고 재발급하면 바뀐다",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        String refreshToken
) {
    public static TokenResponse of(
            String accessToken,
            String refreshToken
    ) {
        return TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }
}
