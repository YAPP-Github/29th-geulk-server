package com.yapp.geulk.auth.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ReissueTokenRequest(
        @NotBlank
        String refreshToken
) {}
