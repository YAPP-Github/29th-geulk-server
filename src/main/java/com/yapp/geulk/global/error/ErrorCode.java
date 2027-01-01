package com.yapp.geulk.global.error;

import lombok.Getter;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;

import static org.springframework.http.HttpStatus.BAD_REQUEST;
import static org.springframework.http.HttpStatus.FORBIDDEN;
import static org.springframework.http.HttpStatus.INTERNAL_SERVER_ERROR;
import static org.springframework.http.HttpStatus.METHOD_NOT_ALLOWED;
import static org.springframework.http.HttpStatus.NOT_FOUND;
import static org.springframework.http.HttpStatus.SERVICE_UNAVAILABLE;
import static org.springframework.http.HttpStatus.UNAUTHORIZED;
import static org.springframework.http.HttpStatus.UNSUPPORTED_MEDIA_TYPE;

@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    // Common
    COMMON_INVALID_REQUEST(BAD_REQUEST, "요청 값이 올바르지 않습니다."),
    COMMON_NOT_FOUND(NOT_FOUND, "요청한 대상을 찾을 수 없습니다."),
    COMMON_METHOD_NOT_ALLOWED(METHOD_NOT_ALLOWED, "지원하지 않는 요청 방식입니다."),
    COMMON_UNSUPPORTED_MEDIA_TYPE(UNSUPPORTED_MEDIA_TYPE, "지원하지 않는 데이터 형식입니다."),
    COMMON_INTERNAL_ERROR(INTERNAL_SERVER_ERROR, "일시적인 오류가 발생했습니다. 잠시 후 다시 시도해 주세요."),

    // Auth
    AUTH_UNAUTHORIZED(UNAUTHORIZED, "로그인이 필요합니다."),
    AUTH_FORBIDDEN(FORBIDDEN, "접근 권한이 없습니다."),
    AUTH_INVALID_SOCIAL_TOKEN(UNAUTHORIZED, "소셜 로그인에 실패했습니다. 다시 시도해 주세요."),
    AUTH_INVALID_REFRESH_TOKEN(UNAUTHORIZED, "로그인이 만료되었습니다. 다시 로그인해 주세요."),
    AUTH_PROVIDER_UNAVAILABLE(SERVICE_UNAVAILABLE, "소셜 로그인을 잠시 사용할 수 없습니다. 잠시 후 다시 시도해 주세요."),

    // File
    FILE_UNSUPPORTED_TYPE(BAD_REQUEST, "지원하지 않는 파일 형식입니다."),
    FILE_TOO_LARGE(BAD_REQUEST, "파일 용량이 너무 큽니다."),
    FILE_INVALID_KEY(BAD_REQUEST, "올바르지 않은 파일입니다."),
    FILE_NOT_UPLOADED(BAD_REQUEST, "파일이 업로드되지 않았습니다. 다시 시도해 주세요."),
    FILE_STORAGE_UNAVAILABLE(SERVICE_UNAVAILABLE, "파일을 잠시 사용할 수 없습니다. 잠시 후 다시 시도해 주세요.");

    private final HttpStatus status;
    private final String message;
}
