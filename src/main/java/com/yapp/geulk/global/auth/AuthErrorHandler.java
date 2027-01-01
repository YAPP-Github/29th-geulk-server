package com.yapp.geulk.global.auth;

import com.yapp.geulk.global.error.ErrorCode;
import com.yapp.geulk.global.error.RestApiException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.web.AuthenticationEntryPoint;
import org.springframework.security.web.access.AccessDeniedHandler;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerExceptionResolver;

import static com.yapp.geulk.global.error.ErrorCode.AUTH_FORBIDDEN;
import static com.yapp.geulk.global.error.ErrorCode.AUTH_UNAUTHORIZED;

@Component
@RequiredArgsConstructor
public class AuthErrorHandler implements AuthenticationEntryPoint, AccessDeniedHandler {

    private final HandlerExceptionResolver handlerExceptionResolver;

    @Override
    public void commence(
            HttpServletRequest request,
            HttpServletResponse response,
            AuthenticationException e
    ) {
        resolve(request, response, AUTH_UNAUTHORIZED);
    }

    @Override
    public void handle(
            HttpServletRequest request,
            HttpServletResponse response,
            AccessDeniedException e
    ) {
        resolve(request, response, AUTH_FORBIDDEN);
    }

    private void resolve(
            HttpServletRequest request,
            HttpServletResponse response,
            ErrorCode errorCode
    ) {
        handlerExceptionResolver.resolveException(request, response, null, new RestApiException(errorCode));
    }
}
