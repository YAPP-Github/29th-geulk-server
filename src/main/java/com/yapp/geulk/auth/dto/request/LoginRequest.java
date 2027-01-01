package com.yapp.geulk.auth.dto.request;

import com.yapp.geulk.socialaccount.domain.SocialProvider;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record LoginRequest(
        @NotNull
        SocialProvider provider,

        @NotBlank
        String idToken
) {}
