package com.yapp.geulk.global.s3;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

@Getter
@RequiredArgsConstructor
public enum S3FileType {
    JPEG("image/jpeg", "jpg"),
    PNG("image/png", "png"),
    M4A("audio/mp4", "m4a");

    private final String contentType;
    private final String extension;
}
