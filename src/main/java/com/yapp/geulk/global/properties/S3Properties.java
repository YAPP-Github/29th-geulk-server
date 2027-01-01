package com.yapp.geulk.global.properties;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import java.net.URI;
import java.time.Duration;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties("s3")
public record S3Properties(
        @NotBlank String bucket,
        @NotBlank String region,
        @NotNull Duration uploadUrlTtl,
        @NotNull Duration downloadUrlTtl,
        URI endpoint
) {}
