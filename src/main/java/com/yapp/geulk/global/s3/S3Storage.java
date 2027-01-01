package com.yapp.geulk.global.s3;

import com.yapp.geulk.global.common.KoreanTime;
import com.yapp.geulk.global.error.RestApiException;
import com.yapp.geulk.global.properties.S3Properties;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;
import java.util.function.Supplier;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import software.amazon.awssdk.core.exception.SdkException;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;
import software.amazon.awssdk.services.s3.presigner.model.PresignedPutObjectRequest;

import static com.yapp.geulk.global.error.ErrorCode.FILE_INVALID_KEY;
import static com.yapp.geulk.global.error.ErrorCode.FILE_NOT_UPLOADED;
import static com.yapp.geulk.global.error.ErrorCode.FILE_STORAGE_UNAVAILABLE;

@Component
@RequiredArgsConstructor
public class S3Storage {

    private static final Logger log = LoggerFactory.getLogger(S3Storage.class);

    private final S3Client s3Client;
    private final S3Presigner s3Presigner;
    private final S3Properties s3Properties;
    private final KoreanTime koreanTime;

    public S3UploadUrl createUploadUrl(
            S3FileCategory category,
            Long memberId,
            String contentType,
            long contentLength
    ) {
        S3FileType fileType = category.validate(contentType, contentLength);
        String key = category.createKeyPrefix(memberId) + UUID.randomUUID() + "." + fileType.getExtension();
        LocalDateTime expiresAt = koreanTime.now().plus(s3Properties.uploadUrlTtl());

        PresignedPutObjectRequest presignedRequest = callS3(() -> s3Presigner.presignPutObject(presign -> presign
                .signatureDuration(s3Properties.uploadUrlTtl())
                .putObjectRequest(put -> put
                        .bucket(s3Properties.bucket())
                        .key(key)
                        .contentType(contentType)
                        .contentLength(contentLength)
                )
        ));

        Map<String, String> headers = Map.of(
                "Content-Type", contentType,
                "Content-Length", String.valueOf(contentLength)
        );

        return new S3UploadUrl(key, presignedRequest.url().toString(), headers, expiresAt);
    }

    public void validateUploaded(
            S3FileCategory category,
            Long memberId,
            String key
    ) {
        if (key == null || !key.startsWith(category.createKeyPrefix(memberId))) {
            throw new RestApiException(FILE_INVALID_KEY);
        }

        HeadObjectResponse uploadedFile = callS3(() -> findUploadedFile(key));
        category.validate(uploadedFile.contentType(), uploadedFile.contentLength());
    }

    public String createDownloadUrl(String key) {
        return callS3(() -> s3Presigner.presignGetObject(presign -> presign
                .signatureDuration(s3Properties.downloadUrlTtl())
                .getObjectRequest(get -> get.bucket(s3Properties.bucket()).key(key))
        )).url().toString();
    }

    public void deleteFile(String key) {
        callS3(() -> s3Client.deleteObject(delete -> delete.bucket(s3Properties.bucket()).key(key)));
    }

    private HeadObjectResponse findUploadedFile(String key) {
        try {
            return s3Client.headObject(head -> head.bucket(s3Properties.bucket()).key(key));
        } catch (NoSuchKeyException e) {
            throw new RestApiException(FILE_NOT_UPLOADED);
        }
    }

    private <T> T callS3(Supplier<T> s3Call) {
        try {
            return s3Call.get();
        } catch (SdkException e) {
            log.error("파일 저장소 호출 실패", e);
            throw new RestApiException(FILE_STORAGE_UNAVAILABLE);
        }
    }
}
