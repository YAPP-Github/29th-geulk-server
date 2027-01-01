package com.yapp.geulk.global.common;

import com.yapp.fixture.AuditedEntity;
import com.yapp.geulk.TestcontainersConfiguration;
import com.yapp.geulk.global.config.JpaAuditingConfig;
import com.yapp.geulk.global.config.TimeConfig;
import java.time.LocalDateTime;
import java.time.ZoneId;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;

import static java.time.temporal.ChronoUnit.MINUTES;
import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

@Tag("integration")
@Import({
    TestcontainersConfiguration.class,
    JpaAuditingConfig.class,
    TimeConfig.class,
    KoreanTime.class
})
@DataJpaTest(
        properties = {
            "spring.jpa.hibernate.ddl-auto=create-drop",
            "spring.flyway.enabled=false",
            "spring.data.jpa.repositories.enabled=false"
        }
)
class BaseTimeEntityTest {

    @Autowired
    private TestEntityManager entityManager;

    @Test
    @DisplayName("저장하면 생성 시각과 수정 시각이 기록된다")
    void recordOnPersist() {
        AuditedEntity saved = reload(entityManager.persistAndFlush(new AuditedEntity("처음")));

        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isEqualTo(saved.getCreatedAt());
    }

    @Test
    @DisplayName("서버 시간대와 상관없이 한국 시각으로 기록된다")
    void recordInKoreanTime() {
        AuditedEntity saved = reload(entityManager.persistAndFlush(new AuditedEntity("처음")));

        assertThat(saved.getCreatedAt())
                .isCloseTo(
                        LocalDateTime.now(ZoneId.of("Asia/Seoul")), within(1, MINUTES)
                );
    }

    @Test
    @DisplayName("수정하면 수정 시각만 바뀐다")
    void recordOnUpdate() {
        AuditedEntity saved = reload(entityManager.persistAndFlush(new AuditedEntity("처음")));
        LocalDateTime createdAt = saved.getCreatedAt();

        saved.rename("나중");
        AuditedEntity updated = reload(entityManager.persistAndFlush(saved));

        assertThat(updated.getCreatedAt()).isEqualTo(createdAt);
        assertThat(updated.getUpdatedAt()).isAfter(createdAt);
    }

    private AuditedEntity reload(AuditedEntity entity) {
        entityManager.clear();
        return entityManager.find(AuditedEntity.class, entity.getId());
    }

    @TestConfiguration(proxyBeanMethods = false)
    @EntityScan(basePackageClasses = AuditedEntity.class)
    static class AuditedEntityConfiguration {}
}
