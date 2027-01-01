package com.yapp.geulk.global.s3;

import com.yapp.geulk.global.common.KoreanTime;
import com.yapp.geulk.global.error.ErrorCode;
import com.yapp.geulk.global.error.RestApiException;
import com.yapp.geulk.global.properties.S3Properties;
import java.net.URI;
import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.LocalDateTime;
import java.util.function.Consumer;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentMatchers;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import software.amazon.awssdk.auth.credentials.AwsBasicCredentials;
import software.amazon.awssdk.auth.credentials.StaticCredentialsProvider;
import software.amazon.awssdk.core.exception.SdkClientException;
import software.amazon.awssdk.regions.Region;
import software.amazon.awssdk.services.s3.S3Client;
import software.amazon.awssdk.services.s3.model.DeleteObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectRequest;
import software.amazon.awssdk.services.s3.model.HeadObjectResponse;
import software.amazon.awssdk.services.s3.model.NoSuchKeyException;
import software.amazon.awssdk.services.s3.presigner.S3Presigner;

import static com.yapp.geulk.global.error.ErrorCode.FILE_INVALID_KEY;
import static com.yapp.geulk.global.error.ErrorCode.FILE_NOT_UPLOADED;
import static com.yapp.geulk.global.error.ErrorCode.FILE_STORAGE_UNAVAILABLE;
import static com.yapp.geulk.global.error.ErrorCode.FILE_TOO_LARGE;
import static com.yapp.geulk.global.error.ErrorCode.FILE_UNSUPPORTED_TYPE;
import static com.yapp.geulk.global.s3.S3FileCategory.CHAT_PHOTO;
import static java.time.ZoneOffset.UTC;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verifyNoInteractions;

@ExtendWith(MockitoExtension.class)
class S3StorageTest {

    private static final Long MEMBER_ID = 1L;
    private static final String KEY = "chat-photos/1/photo.jpg";
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2027-01-02T03:00:00Z"), UTC);

    @Mock
    private S3Client s3Client;

    private S3Storage s3Storage;

    @BeforeEach
    void setUp() {
        S3Properties properties = new S3Properties(
                "bucket",
                "ap-northeast-2",
                Duration.ofMinutes(10),
                Duration.ofHours(1),
                null
        );
        S3Presigner s3Presigner = S3Presigner.builder()
                .region(Region.of(properties.region()))
                .credentialsProvider(StaticCredentialsProvider.create(AwsBasicCredentials.create("id", "secret")))
                .build();
        s3Storage = new S3Storage(s3Client, s3Presigner, properties, new KoreanTime(CLOCK));
    }

    @Test
    @DisplayName("업로드 URL은 회원 경로의 key와 만료 시각을 함께 준다")
    void createUploadUrl() {
        S3UploadUrl uploadUrl = s3Storage.createUploadUrl(CHAT_PHOTO, MEMBER_ID, "image/jpeg", 100);

        assertThat(uploadUrl.key()).matches("chat-photos/1/[0-9a-f-]{36}\\.jpg");
        assertThat(URI.create(uploadUrl.url()).getPath()).isEqualTo("/" + uploadUrl.key());
        assertThat(uploadUrl.url()).contains("X-Amz-Expires=600");
        assertThat(uploadUrl.expiresAt()).isEqualTo(LocalDateTime.of(2027, 1, 2, 12, 10));
    }

    @Test
    @DisplayName("형식과 용량을 서명해 다른 파일을 올리지 못하게 한다")
    void signTypeAndLength() {
        S3UploadUrl uploadUrl = s3Storage.createUploadUrl(CHAT_PHOTO, MEMBER_ID, "image/jpeg", 100);

        // 서명된 헤더가 늘면 앱에 알려 주는 headers도 함께 늘려야 한다
        assertThat(uploadUrl.url()).contains("X-Amz-SignedHeaders=content-length%3Bcontent-type%3Bhost");
        assertThat(uploadUrl.headers())
                .containsOnlyKeys("Content-Type", "Content-Length")
                .containsEntry("Content-Type", "image/jpeg")
                .containsEntry("Content-Length", "100");
    }

    @Test
    @DisplayName("허용하지 않은 형식은 업로드 URL을 받을 수 없다")
    void createUploadUrlWithUnsupportedType() {
        assertFails(
                FILE_UNSUPPORTED_TYPE,
                () -> s3Storage.createUploadUrl(CHAT_PHOTO, MEMBER_ID, "image/heic", 100)
        );
    }

    @Test
    @DisplayName("올라간 파일이 규칙에 맞으면 통과한다")
    void validateUploaded() {
        givenUploadedFile("image/jpeg", 100L);

        assertThatCode(() -> s3Storage.validateUploaded(CHAT_PHOTO, MEMBER_ID, KEY))
                .doesNotThrowAnyException();
    }

    @ParameterizedTest
    @NullSource
    @ValueSource(strings = {"chat-photos/2/photo.jpg", "chat-photos/11/photo.jpg", "verifications/1/photo.jpg"})
    @DisplayName("다른 회원이나 다른 용도의 key는 S3를 부르지 않고 거절한다")
    void validateOtherKey(String key) {
        assertFails(
                FILE_INVALID_KEY,
                () -> s3Storage.validateUploaded(CHAT_PHOTO, MEMBER_ID, key)
        );
        verifyNoInteractions(s3Client);
    }

    @Test
    @DisplayName("올라가지 않은 파일은 등록할 수 없다")
    void validateNotUploaded() {
        given(s3Client.headObject(ArgumentMatchers.<Consumer<HeadObjectRequest.Builder>>any()))
                .willThrow(NoSuchKeyException.builder().build());

        assertFails(
                FILE_NOT_UPLOADED,
                () -> s3Storage.validateUploaded(CHAT_PHOTO, MEMBER_ID, KEY)
        );
    }

    @Test
    @DisplayName("올라간 파일의 용량이 규칙을 넘으면 등록할 수 없다")
    void validateTooLargeFile() {
        givenUploadedFile("image/jpeg", 11L * 1024 * 1024);

        assertFails(
                FILE_TOO_LARGE,
                () -> s3Storage.validateUploaded(CHAT_PHOTO, MEMBER_ID, KEY)
        );
    }

    @Test
    @DisplayName("조회 URL은 S3를 부르지 않고 만든다")
    void createDownloadUrl() {
        String downloadUrl = s3Storage.createDownloadUrl(KEY);

        assertThat(URI.create(downloadUrl).getPath()).isEqualTo("/" + KEY);
        assertThat(downloadUrl).contains("X-Amz-Expires=3600");
        verifyNoInteractions(s3Client);
    }

    @Test
    @DisplayName("S3에 문제가 생기면 저장소 에러로 바꾼다")
    void storageFailure() {
        given(s3Client.headObject(ArgumentMatchers.<Consumer<HeadObjectRequest.Builder>>any()))
                .willThrow(SdkClientException.create("timeout"));
        given(s3Client.deleteObject(ArgumentMatchers.<Consumer<DeleteObjectRequest.Builder>>any()))
                .willThrow(SdkClientException.create("timeout"));

        assertFails(
                FILE_STORAGE_UNAVAILABLE,
                () -> s3Storage.validateUploaded(CHAT_PHOTO, MEMBER_ID, KEY)
        );
        assertFails(FILE_STORAGE_UNAVAILABLE, () -> s3Storage.deleteFile(KEY));
    }

    private void givenUploadedFile(
            String contentType,
            Long contentLength
    ) {
        HeadObjectResponse uploadedFile = HeadObjectResponse.builder()
                .contentType(contentType)
                .contentLength(contentLength)
                .build();
        given(s3Client.headObject(ArgumentMatchers.<Consumer<HeadObjectRequest.Builder>>any()))
                .willReturn(uploadedFile);
    }

    private void assertFails(
            ErrorCode errorCode,
            ThrowingCallable action
    ) {
        assertThatThrownBy(action)
                .isInstanceOf(RestApiException.class)
                .extracting("errorCode")
                .isEqualTo(errorCode);
    }
}
