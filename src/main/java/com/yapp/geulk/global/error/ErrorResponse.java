package com.yapp.geulk.global.error;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;
import static lombok.AccessLevel.PRIVATE;

@Builder(access = PRIVATE)
public record ErrorResponse(
        @Schema(
                description = "에러 코드",
                example = "COMMON_INVALID_REQUEST",
                requiredMode = REQUIRED
        )
        String code,

        @Schema(
                description = "사용자에게 그대로 보여 주는 문구",
                requiredMode = REQUIRED
        )
        String message
) {
    public static ErrorResponse from(ErrorCode errorCode) {
        return ErrorResponse.builder()
                .code(errorCode.name())
                .message(errorCode.getMessage())
                .build();
    }
}
