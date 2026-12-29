package com.yapp.fixture;

import com.yapp.geulk.global.common.BaseTimeEntity;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import lombok.AccessLevel;
import lombok.Getter;
import lombok.NoArgsConstructor;

// com.yapp.geulk 안에 두면 다른 통합 테스트의 스키마 검증(ddl-auto: validate)에 걸린다
@Entity
@Table(name = "audited_entities")
@Getter
@NoArgsConstructor(access = AccessLevel.PROTECTED)
public class AuditedEntity extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String name;

    public AuditedEntity(String name) {
        this.name = name;
    }

    public void rename(String name) {
        this.name = name;
    }
}
