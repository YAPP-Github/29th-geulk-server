package com.yapp.geulk.member.domain;

import com.yapp.geulk.global.common.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;

import static jakarta.persistence.GenerationType.IDENTITY;
import static lombok.AccessLevel.PROTECTED;

@Entity
@Getter
@Table(name = "members")
@NoArgsConstructor(access = PROTECTED)
public class Member extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @Column
    private String nickname;

    @Column
    private String profileImageUrl;

    @Column
    private LocalDateTime onboardedAt;

    @Column(nullable = false)
    private LocalDateTime lastActiveAt;

    @Column
    private LocalDateTime deletedAt;

    public static Member create(LocalDateTime now) {
        Member member = new Member();
        member.lastActiveAt = now;
        return member;
    }

    public boolean isOnboarded() {
        return onboardedAt != null;
    }
}
