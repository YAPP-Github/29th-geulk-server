package com.yapp.geulk.auth.controller;

import com.yapp.geulk.auth.dto.request.LoginRequest;
import com.yapp.geulk.auth.dto.request.ReissueTokenRequest;
import com.yapp.geulk.auth.dto.response.LoginResponse;
import com.yapp.geulk.auth.dto.response.TokenResponse;
import com.yapp.geulk.auth.service.AuthService;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@SecurityRequirements
@RequiredArgsConstructor
@RequestMapping("/api/v1/auth")
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<LoginResponse> login(@Valid @RequestBody LoginRequest request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/reissue")
    public ResponseEntity<TokenResponse> reissueToken(@Valid @RequestBody ReissueTokenRequest request) {
        return ResponseEntity.ok(authService.reissueToken(request));
    }
}
