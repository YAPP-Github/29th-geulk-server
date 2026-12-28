package com.yapp.geulk.global.response;

import static org.assertj.core.api.Assertions.assertThat;

import java.util.List;
import java.util.function.Function;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class CursorResponseTest {

    @Test
    @DisplayName("size보다 많이 조회되면 넘친 항목을 버리고 마지막 항목을 다음 커서로 준다")
    void hasNextPage() {
        CursorResponse<Long> response =
                CursorResponse.of(List.of(9L, 8L, 7L), 2, Function.identity());

        assertThat(response.items()).containsExactly(9L, 8L);
        assertThat(response.nextCursor()).isEqualTo(8L);
    }

    @Test
    @DisplayName("정확히 size개면 다음 커서가 없다")
    void exactlySize() {
        CursorResponse<Long> response = CursorResponse.of(List.of(9L, 8L), 2, Function.identity());

        assertThat(response.items()).containsExactly(9L, 8L);
        assertThat(response.nextCursor()).isNull();
    }

    @Test
    @DisplayName("조회 결과가 없으면 빈 목록과 빈 커서를 준다")
    void empty() {
        CursorResponse<Long> response = CursorResponse.of(List.of(), 2, Function.identity());

        assertThat(response.items()).isEmpty();
        assertThat(response.nextCursor()).isNull();
    }
}
