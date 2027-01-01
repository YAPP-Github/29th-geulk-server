package com.yapp.geulk.global.error;

import java.util.List;
import org.jspecify.annotations.Nullable;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpStatusCode;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.BindException;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.context.request.WebRequest;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

import static com.yapp.geulk.global.error.ErrorCode.COMMON_INTERNAL_ERROR;
import static com.yapp.geulk.global.error.ErrorCode.COMMON_INVALID_REQUEST;
import static com.yapp.geulk.global.error.ErrorCode.COMMON_METHOD_NOT_ALLOWED;
import static com.yapp.geulk.global.error.ErrorCode.COMMON_NOT_FOUND;
import static com.yapp.geulk.global.error.ErrorCode.COMMON_UNSUPPORTED_MEDIA_TYPE;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(RestApiException.class)
    public ResponseEntity<ErrorResponse> handleRestApiException(RestApiException e) {
        return toResponse(e.getErrorCode());
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ErrorResponse> handleException(Exception e) {
        logger.error("처리하지 못한 예외", e);
        return toResponse(COMMON_INTERNAL_ERROR);
    }

    @Override
    protected @Nullable ResponseEntity<Object> handleExceptionInternal(
            Exception e,
            @Nullable Object body,
            HttpHeaders headers,
            HttpStatusCode statusCode,
            WebRequest request
    ) {
        ErrorCode errorCode = resolveErrorCode(statusCode);
        logMvcException(e, errorCode, request);
        return super.handleExceptionInternal(
                e, ErrorResponse.from(errorCode), headers, errorCode.getStatus(), request
        );
    }

    private ErrorCode resolveErrorCode(HttpStatusCode statusCode) {
        if (statusCode.is5xxServerError()) {
            return COMMON_INTERNAL_ERROR;
        }
        return switch (statusCode.value()) {
            case 404 -> COMMON_NOT_FOUND;
            case 405 -> COMMON_METHOD_NOT_ALLOWED;
            case 415 -> COMMON_UNSUPPORTED_MEDIA_TYPE;
            default -> COMMON_INVALID_REQUEST;
        };
    }

    private void logMvcException(
            Exception e,
            ErrorCode errorCode,
            WebRequest request
    ) {
        if (errorCode.getStatus().is5xxServerError()) {
            logger.error("요청 처리 실패", e);
            return;
        }
        List<String> invalidFields =
                e instanceof BindException bindException
                        ? bindException.getFieldErrors().stream()
                                .map(error -> error.getField() + "(" + error.getCode() + ")")
                                .toList()
                        : List.of();
        logger.warn(
                "%s %s %s %s"
                        .formatted(
                                errorCode,
                                request.getDescription(false),
                                e.getClass().getSimpleName(),
                                invalidFields
                        )
        );
    }

    private ResponseEntity<ErrorResponse> toResponse(ErrorCode errorCode) {
        return ResponseEntity.status(errorCode.getStatus()).body(ErrorResponse.from(errorCode));
    }
}
