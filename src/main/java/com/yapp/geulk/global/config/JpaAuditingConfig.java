package com.yapp.geulk.global.config;

import com.yapp.geulk.global.common.KoreanTime;
import java.util.Optional;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.data.auditing.DateTimeProvider;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;

@Configuration
@EnableJpaAuditing(dateTimeProviderRef = "koreanDateTimeProvider")
public class JpaAuditingConfig {

    @Bean
    public DateTimeProvider koreanDateTimeProvider(KoreanTime koreanTime) {
        return () -> Optional.of(koreanTime.now());
    }
}
