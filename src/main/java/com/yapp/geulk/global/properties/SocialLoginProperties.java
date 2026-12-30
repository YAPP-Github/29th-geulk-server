package com.yapp.geulk.global.properties;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import java.net.URL;
import java.util.Set;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("social-login")
public record SocialLoginProperties(
        @Valid @NotNull Provider apple,
        @Valid @NotNull Provider kakao
) {

    public record Provider(
            @NotBlank String issuer,
            @NotNull URL jwkSetUrl,
            @NotEmpty Set<String> audiences
    ) {}
}
