package com.yapp.geulk.global.response;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;

public record CursorRequest(
        Long cursor,
        @Min(1) @Max(CursorRequest.MAX_SIZE) Integer size
) {

    public static final int DEFAULT_SIZE = 20;
    public static final int MAX_SIZE = 50;

    public int sizeOrDefault() {
        return size == null ? DEFAULT_SIZE : size;
    }
}
