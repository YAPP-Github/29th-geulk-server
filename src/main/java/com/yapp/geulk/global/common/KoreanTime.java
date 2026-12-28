package com.yapp.geulk.global.common;

import java.time.Clock;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.ZoneId;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class KoreanTime {

    private static final ZoneId KOREA = ZoneId.of("Asia/Seoul");

    private final Clock clock;

    public LocalDateTime now() {
        return LocalDateTime.ofInstant(clock.instant(), KOREA);
    }

    public LocalDate today() {
        return now().toLocalDate();
    }
}
