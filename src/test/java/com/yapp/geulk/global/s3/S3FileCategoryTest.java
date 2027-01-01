package com.yapp.geulk.global.s3;

import com.yapp.geulk.global.error.ErrorCode;
import com.yapp.geulk.global.error.RestApiException;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;

import static com.yapp.geulk.global.error.ErrorCode.COMMON_INVALID_REQUEST;
import static com.yapp.geulk.global.error.ErrorCode.FILE_TOO_LARGE;
import static com.yapp.geulk.global.error.ErrorCode.FILE_UNSUPPORTED_TYPE;
import static com.yapp.geulk.global.s3.S3FileCategory.CHAT_PHOTO;
import static com.yapp.geulk.global.s3.S3FileCategory.DRAWING;
import static com.yapp.geulk.global.s3.S3FileCategory.VOICE;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class S3FileCategoryTest {

    private static final long MEGABYTE = 1024 * 1024;

    @ParameterizedTest(name = "{0} {1} {2}MB")
    @CsvSource({
            "VERIFICATION_PHOTO, image/jpeg, 10, JPEG",
            "VERIFICATION_PHOTO, image/png, 10, PNG",
            "CHAT_PHOTO, image/jpeg, 10, JPEG",
            "DRAWING, image/png, 5, PNG",
            "VOICE, audio/mp4, 5, M4A"
    })
    @DisplayName("허용한 형식은 최대 용량까지 올릴 수 있다")
    void allowedUpToMax(
            S3FileCategory category,
            String contentType,
            long maxMegabytes,
            S3FileType expected
    ) {
        assertThat(category.validate(contentType, maxMegabytes * MEGABYTE)).isEqualTo(expected);
        assertFails(FILE_TOO_LARGE, category, contentType, maxMegabytes * MEGABYTE + 1);
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"image/heic", "image/gif", "audio/mp4", ""})
    @DisplayName("허용하지 않은 형식은 올릴 수 없다")
    void unsupportedType(String contentType) {
        assertFails(FILE_UNSUPPORTED_TYPE, CHAT_PHOTO, contentType, 1);
    }

    @Test
    @DisplayName("손그림은 JPEG로 올릴 수 없다")
    void drawingAsJpeg() {
        assertFails(FILE_UNSUPPORTED_TYPE, DRAWING, "image/jpeg", 1);
    }

    @ParameterizedTest
    @ValueSource(longs = {0, -1})
    @DisplayName("빈 파일은 올릴 수 없다")
    void emptyFile(long contentLength) {
        assertFails(COMMON_INVALID_REQUEST, VOICE, "audio/mp4", contentLength);
    }

    private void assertFails(
            ErrorCode errorCode,
            S3FileCategory category,
            String contentType,
            long contentLength
    ) {
        assertThatThrownBy(() -> category.validate(contentType, contentLength))
                .isInstanceOf(RestApiException.class)
                .extracting("errorCode")
                .isEqualTo(errorCode);
    }
}
