package com.yapp.geulk.global.s3;

import java.time.LocalDateTime;
import java.util.Map;

public record S3UploadUrl(
        String key,
        String url,
        Map<String, String> headers,
        LocalDateTime expiresAt
) {}
