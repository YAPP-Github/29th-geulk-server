package com.yapp.geulk.auth.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record LoginResponse(
        @Schema(
                description = "API 요청에 쓰는 토큰. 1시간 유효",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        String accessToken,

        @Schema(
                description = "재발급에 쓰는 토큰. 30일 유효하고 재발급하면 바뀐다",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        String refreshToken,

        @Schema(
                description = "온보딩 완료 여부. false면 온보딩, true면 홈으로 이동한다",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        boolean onboarded
) {
    public static LoginResponse of(
            TokenResponse tokenResponse,
            boolean onboarded
    ) {
        return LoginResponse.builder()
                .accessToken(tokenResponse.accessToken())
                .refreshToken(tokenResponse.refreshToken())
                .onboarded(onboarded)
                .build();
    }
}
