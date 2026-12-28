package com.yapp.geulk.notificationsetting.domain;

import com.yapp.geulk.global.common.BaseTimeEntity;
import com.yapp.geulk.member.domain.Member;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import static jakarta.persistence.FetchType.LAZY;
import static jakarta.persistence.GenerationType.IDENTITY;
import static lombok.AccessLevel.PROTECTED;

@Entity
@Getter
@Table(name = "notification_settings")
@NoArgsConstructor(access = PROTECTED)
public class NotificationSetting extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @OneToOne(fetch = LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Column(nullable = false)
    private boolean pushEnabled;

    @Column(nullable = false)
    private boolean scratchPushEnabled;

    @Column(nullable = false)
    private boolean verifyPushEnabled;

    @Column(nullable = false)
    private boolean missPushEnabled;

    @Column(nullable = false)
    private boolean penaltyPushEnabled;
}
