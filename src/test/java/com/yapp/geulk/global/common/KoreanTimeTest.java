package com.yapp.geulk.global.common;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

class KoreanTimeTest {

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

    @Test
    @DisplayName("날짜의 시작 시각은 한국 자정이다")
    void startOfDay() {
        KoreanTime koreanTime = koreanTimeAt("2026-12-27T00:00:00Z");
        Instant start = koreanTime.startOfDay(LocalDate.of(2027, 1, 1));

        assertThat(start).isEqualTo(Instant.parse("2026-12-31T15:00:00Z"));
        assertThat(koreanTime.toDate(start)).isEqualTo(LocalDate.of(2027, 1, 1));
        assertThat(koreanTime.toDate(start.minusNanos(1))).isEqualTo(LocalDate.of(2026, 12, 31));
    }

    private KoreanTime koreanTimeAt(String instant) {
        return new KoreanTime(Clock.fixed(Instant.parse(instant), ZoneOffset.UTC));
    }
}
