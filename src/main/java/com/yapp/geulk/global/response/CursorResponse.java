package com.yapp.geulk.global.response;

import java.util.List;
import java.util.function.Function;
import org.jspecify.annotations.Nullable;

public record CursorResponse<T>(
        List<T> items,
        @Nullable Long nextCursor
) {

    public static <T> CursorResponse<T> of(
            List<T> fetched,
            int size,
            Function<T, Long> cursorExtractor
    ) {
        if (fetched.size() <= size) {
            return new CursorResponse<>(List.copyOf(fetched), null);
        }
        List<T> items = List.copyOf(fetched.subList(0, size));
        return new CursorResponse<>(items, cursorExtractor.apply(items.getLast()));
    }
}
