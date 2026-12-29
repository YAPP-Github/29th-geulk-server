package com.yapp.geulk.global.common;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneOffset;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import static org.assertj.core.api.Assertions.assertThat;

class KoreanTimeTest {

    @Test
    @DisplayName("현재 시각은 시계의 시간대와 상관없이 한국 시각이다")
    void now() {
        assertThat(koreanTimeAt("2026-12-27T15:30:00Z").now())
                .isEqualTo(LocalDateTime.of(2026, 12, 28, 0, 30));
    }

    @Test
    @DisplayName("한국 자정 직전이면 오늘은 아직 바뀌지 않는다")
    void todayBeforeMidnight() {
        assertThat(koreanTimeAt("2026-12-27T14:59:59Z").today())
                .isEqualTo(LocalDate.of(2026, 12, 27));
    }

    @Test
    @DisplayName("한국 자정이 되면 UTC 날짜와 상관없이 다음 날이 된다")
    void todayAtMidnight() {
        assertThat(koreanTimeAt("2026-12-27T15:00:00Z").today())
                .isEqualTo(LocalDate.of(2026, 12, 28));
    }

    private KoreanTime koreanTimeAt(String instant) {
        return new KoreanTime(Clock.fixed(Instant.parse(instant), ZoneOffset.UTC));
    }
}
