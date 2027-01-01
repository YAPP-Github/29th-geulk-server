package com.yapp.fixture;

import com.yapp.geulk.global.error.RestApiException;
import com.yapp.geulk.global.response.CursorRequest;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RestController;

import static com.yapp.geulk.global.error.ErrorCode.COMMON_UNSUPPORTED_MEDIA_TYPE;

// com.yapp.geulk 안에 두면 다른 통합 테스트의 컴포넌트 스캔에 걸린다
@RestController
public class ErrorThrowingController {

    @GetMapping("/rest-api")
    void throwRestApiException() {
        throw new RestApiException(COMMON_UNSUPPORTED_MEDIA_TYPE);
    }

    @GetMapping("/unexpected")
    void throwUnexpectedException() {
        throw new IllegalStateException("secret");
    }

    @GetMapping("/cursor")
    int getSize(@Valid CursorRequest request) {
        return request.sizeOrDefault();
    }

    @PostMapping("/body")
    void postBody(@Valid @RequestBody NameRequest request) {}

    record NameRequest(@NotBlank String name) {}
}
