package com.yapp.geulk.global.common;

import static org.assertj.core.api.Assertions.assertThat;

import com.yapp.fixture.AuditedEntity;
import com.yapp.geulk.TestcontainersConfiguration;
import com.yapp.geulk.global.config.JpaAuditingConfig;
import java.time.Instant;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.boot.jpa.test.autoconfigure.TestEntityManager;
import org.springframework.boot.persistence.autoconfigure.EntityScan;
import org.springframework.boot.test.context.TestConfiguration;
import org.springframework.context.annotation.Import;

@Tag("integration")
@Import({TestcontainersConfiguration.class, JpaAuditingConfig.class})
@DataJpaTest(
        properties = {"spring.jpa.hibernate.ddl-auto=create-drop", "spring.flyway.enabled=false"}
)
class BaseTimeEntityTest {

    @Autowired private TestEntityManager entityManager;

    @Test
    @DisplayName("저장하면 생성 시각과 수정 시각이 기록된다")
    void recordOnPersist() {
        AuditedEntity saved = reload(entityManager.persistAndFlush(new AuditedEntity("처음")));

        assertThat(saved.getCreatedAt()).isNotNull();
        assertThat(saved.getUpdatedAt()).isEqualTo(saved.getCreatedAt());
    }

    @Test
    @DisplayName("수정하면 수정 시각만 바뀐다")
    void recordOnUpdate() {
        AuditedEntity saved = reload(entityManager.persistAndFlush(new AuditedEntity("처음")));
        Instant createdAt = saved.getCreatedAt();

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
