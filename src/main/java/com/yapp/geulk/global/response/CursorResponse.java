package com.yapp.geulk.global.response;

import io.swagger.v3.oas.annotations.media.Schema;
import java.util.List;
import java.util.function.Function;
import lombok.Builder;

import static io.swagger.v3.oas.annotations.media.Schema.RequiredMode.REQUIRED;
import static lombok.AccessLevel.PRIVATE;

@Builder(access = PRIVATE)
public record CursorResponse<T>(
        @Schema(requiredMode = REQUIRED)
        List<T> items,

        @Schema(description = "다음 페이지 요청에 넣을 값. 다음 페이지가 없으면 null")
        Long nextCursor
) {
    public static <T> CursorResponse<T> of(
            List<T> fetched,
            int size,
            Function<T, Long> cursorExtractor
    ) {
        if (fetched.size() <= size) {
            return CursorResponse.<T>builder().items(List.copyOf(fetched)).build();
        }
        List<T> items = List.copyOf(fetched.subList(0, size));
        return CursorResponse.<T>builder()
                .items(items)
                .nextCursor(cursorExtractor.apply(items.getLast()))
                .build();
    }
}
