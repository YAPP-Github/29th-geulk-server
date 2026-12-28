package com.yapp.geulk.global.common;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KoreanTime {

    private static final ZoneId KOREA = ZoneId.of("Asia/Seoul");

    private final Clock clock;

    public LocalDate today() {
        return toDate(clock.instant());
    }

    public LocalDate toDate(Instant instant) {
        return LocalDate.ofInstant(instant, KOREA);
    }

    public Instant startOfDay(LocalDate date) {
        return date.atStartOfDay(KOREA).toInstant();
    }
}
