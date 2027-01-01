package com.yapp.geulk.global.s3;

import com.yapp.geulk.global.error.RestApiException;
import java.util.Set;
import lombok.RequiredArgsConstructor;

import static com.yapp.geulk.global.error.ErrorCode.COMMON_INVALID_REQUEST;
import static com.yapp.geulk.global.error.ErrorCode.FILE_TOO_LARGE;
import static com.yapp.geulk.global.error.ErrorCode.FILE_UNSUPPORTED_TYPE;
import static com.yapp.geulk.global.s3.S3FileType.JPEG;
import static com.yapp.geulk.global.s3.S3FileType.M4A;
import static com.yapp.geulk.global.s3.S3FileType.PNG;

@RequiredArgsConstructor
public enum S3FileCategory {
    VERIFICATION_PHOTO("verifications", Set.of(JPEG, PNG), 10),
    CHAT_PHOTO("chat-photos", Set.of(JPEG, PNG), 10),
    DRAWING("drawings", Set.of(PNG), 5),
    VOICE("voices", Set.of(M4A), 5);

    private static final long BYTES_PER_MEGABYTE = 1024 * 1024;

    private final String directory;
    private final Set<S3FileType> allowedTypes;
    private final long maxMegabytes;

    public S3FileType validate(
            String contentType,
            long contentLength
    ) {
        S3FileType fileType = allowedTypes.stream()
                .filter(allowedType -> allowedType.getContentType().equals(contentType))
                .findFirst()
                .orElseThrow(() -> new RestApiException(FILE_UNSUPPORTED_TYPE));

        if (contentLength <= 0) {
            throw new RestApiException(COMMON_INVALID_REQUEST);
        }

        if (contentLength > maxMegabytes * BYTES_PER_MEGABYTE) {
            throw new RestApiException(FILE_TOO_LARGE);
        }

        return fileType;
    }

    public String createKeyPrefix(Long memberId) {
        return "%s/%d/".formatted(directory, memberId);
    }
}
