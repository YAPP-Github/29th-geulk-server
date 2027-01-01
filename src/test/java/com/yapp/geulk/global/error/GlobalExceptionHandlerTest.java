package com.yapp.geulk.global.error;

import com.yapp.fixture.ErrorThrowingController;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.RequestBuilder;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static com.yapp.geulk.global.error.ErrorCode.COMMON_INTERNAL_ERROR;
import static com.yapp.geulk.global.error.ErrorCode.COMMON_INVALID_REQUEST;
import static com.yapp.geulk.global.error.ErrorCode.COMMON_METHOD_NOT_ALLOWED;
import static com.yapp.geulk.global.error.ErrorCode.COMMON_NOT_FOUND;
import static com.yapp.geulk.global.error.ErrorCode.COMMON_UNSUPPORTED_MEDIA_TYPE;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.not;
import static org.springframework.http.MediaType.APPLICATION_JSON;
import static org.springframework.http.MediaType.TEXT_PLAIN;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.content;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

class GlobalExceptionHandlerTest {

    private final MockMvc mockMvc =
            MockMvcBuilders.standaloneSetup(new ErrorThrowingController())
                    .setControllerAdvice(new GlobalExceptionHandler())
                    .build();

    @Test
    @DisplayName("RestApiException는 에러 코드의 상태와 메시지로 응답한다")
    void restApiException() throws Exception {
        expectError(get("/rest-api"), COMMON_UNSUPPORTED_MEDIA_TYPE);
    }

    @Test
    @DisplayName("본문 검증에 실패하면 400을 반환한다")
    void invalidBody() throws Exception {
        expectError(
                post("/body").contentType(APPLICATION_JSON).content("{\"name\": \" \"}"),
                COMMON_INVALID_REQUEST
        );
    }

    @Test
    @DisplayName("JSON 형식이 잘못되면 400을 반환한다")
    void malformedJson() throws Exception {
        expectError(
                post("/body").contentType(APPLICATION_JSON).content("{"),
                COMMON_INVALID_REQUEST
        );
    }

    @Test
    @DisplayName("커서 size가 상한을 넘으면 400을 반환한다")
    void cursorSizeOverMax() throws Exception {
        mockMvc.perform(get("/cursor?size=50")).andExpect(status().isOk());
        expectError(get("/cursor?size=51"), COMMON_INVALID_REQUEST);
    }

    @Test
    @DisplayName("없는 경로는 404를 반환한다")
    void unknownPath() throws Exception {
        expectError(get("/unknown"), COMMON_NOT_FOUND);
    }

    @Test
    @DisplayName("지원하지 않는 메서드는 405를 반환한다")
    void methodNotAllowed() throws Exception {
        expectError(get("/body"), COMMON_METHOD_NOT_ALLOWED);
    }

    @Test
    @DisplayName("지원하지 않는 형식은 415를 반환한다")
    void unsupportedMediaType() throws Exception {
        expectError(
                post("/body").contentType(TEXT_PLAIN).content("name"),
                COMMON_UNSUPPORTED_MEDIA_TYPE
        );
    }

    @Test
    @DisplayName("예상하지 못한 예외는 원문을 숨기고 500을 반환한다")
    void unexpectedException() throws Exception {
        expectError(get("/unexpected"), COMMON_INTERNAL_ERROR);
        mockMvc.perform(get("/unexpected"))
                .andExpect(content().string(not(containsString("secret"))));
    }

    private void expectError(
            RequestBuilder request,
            ErrorCode errorCode
    ) throws Exception {
        mockMvc.perform(request)
                .andExpect(status().is(errorCode.getStatus().value()))
                .andExpect(jsonPath("$.length()").value(2))
                .andExpect(jsonPath("$.code").value(errorCode.name()))
                .andExpect(jsonPath("$.message").value(errorCode.getMessage()));
    }
}
