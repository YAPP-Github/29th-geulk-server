package com.yapp.geulk.global.s3;

import com.yapp.geulk.S3MockConfiguration;
import com.yapp.geulk.global.common.KoreanTime;
import com.yapp.geulk.global.config.S3Config;
import com.yapp.geulk.global.config.TimeConfig;
import com.yapp.geulk.global.error.RestApiException;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpResponse;
import java.net.http.HttpResponse.BodyHandlers;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import static com.yapp.geulk.global.error.ErrorCode.FILE_NOT_UPLOADED;
import static com.yapp.geulk.global.s3.S3FileCategory.CHAT_PHOTO;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Tag("integration")
@SpringBootTest(classes = {
        S3Storage.class,
        KoreanTime.class,
        S3Config.class,
        TimeConfig.class,
        S3MockConfiguration.class
})
class S3StorageIntegrationTest {

    private static final Long MEMBER_ID = 1L;
    private static final byte[] PHOTO = {1, 2, 3};

    private final HttpClient httpClient = HttpClient.newHttpClient();

    @Autowired
    private S3Storage s3Storage;

    @Test
    @DisplayName("발급한 URL로 올린 파일을 확인하고 조회하고 삭제한다")
    void uploadAndDelete() throws IOException, InterruptedException {
        S3UploadUrl uploadUrl = createUploadUrl();
        // Content-Length는 HttpClient가 본문 크기로 직접 채운다
        HttpRequest uploadRequest = HttpRequest.newBuilder(URI.create(uploadUrl.url()))
                .header("Content-Type", uploadUrl.headers().get("Content-Type"))
                .PUT(BodyPublishers.ofByteArray(PHOTO))
                .build();

        assertThat(httpClient.send(uploadRequest, BodyHandlers.discarding()).statusCode()).isEqualTo(200);
        assertThatCode(() -> validateUploaded(uploadUrl.key())).doesNotThrowAnyException();
        assertThat(download(uploadUrl.key()).body()).isEqualTo(PHOTO);

        s3Storage.deleteFile(uploadUrl.key());

        assertThat(download(uploadUrl.key()).statusCode()).isEqualTo(404);
        assertNotUploaded(uploadUrl.key());
    }

    @Test
    @DisplayName("URL만 발급받고 올리지 않은 파일은 등록할 수 없다")
    void notUploaded() {
        assertNotUploaded(createUploadUrl().key());
    }

    @Test
    @DisplayName("없는 파일을 삭제해도 실패하지 않는다")
    void deleteMissingFile() {
        assertThatCode(() -> s3Storage.deleteFile("chat-photos/1/missing.jpg")).doesNotThrowAnyException();
    }

    private S3UploadUrl createUploadUrl() {
        return s3Storage.createUploadUrl(CHAT_PHOTO, MEMBER_ID, "image/jpeg", PHOTO.length);
    }

    private void validateUploaded(String key) {
        s3Storage.validateUploaded(CHAT_PHOTO, MEMBER_ID, key);
    }

    private HttpResponse<byte[]> download(String key) throws IOException, InterruptedException {
        HttpRequest downloadRequest = HttpRequest.newBuilder(URI.create(s3Storage.createDownloadUrl(key))).build();
        return httpClient.send(downloadRequest, BodyHandlers.ofByteArray());
    }

    private void assertNotUploaded(String key) {
        assertThatThrownBy(() -> validateUploaded(key))
                .isInstanceOf(RestApiException.class)
                .extracting("errorCode")
                .isEqualTo(FILE_NOT_UPLOADED);
    }
}
