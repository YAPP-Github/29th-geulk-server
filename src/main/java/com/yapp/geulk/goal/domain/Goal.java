package com.yapp.geulk.goal.domain;

import com.yapp.geulk.global.common.BaseTimeEntity;
import com.yapp.geulk.roommember.domain.RoomMember;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import lombok.Getter;
import lombok.NoArgsConstructor;

import static jakarta.persistence.FetchType.LAZY;
import static jakarta.persistence.GenerationType.IDENTITY;
import static lombok.AccessLevel.PROTECTED;

@Entity
@Getter
@Table(name = "goals")
@NoArgsConstructor(access = PROTECTED)
public class Goal extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @OneToOne(fetch = LAZY)
    @JoinColumn(name = "room_member_id", nullable = false)
    private RoomMember roomMember;

    @Column(nullable = false)
    private String title;

    @Column(nullable = false)
    private int cycleDays;

    @Column(nullable = false)
    private int requiredCount;

    @Column(nullable = false)
    private LocalDate startDate;
}
