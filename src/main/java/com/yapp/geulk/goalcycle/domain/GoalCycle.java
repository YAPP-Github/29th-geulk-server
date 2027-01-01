package com.yapp.geulk.goalcycle.domain;

import com.yapp.geulk.global.common.BaseTimeEntity;
import com.yapp.geulk.goal.domain.Goal;
import com.yapp.geulk.penaltybattle.domain.PenaltyBattle;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;

import static jakarta.persistence.EnumType.STRING;
import static jakarta.persistence.FetchType.LAZY;
import static jakarta.persistence.GenerationType.IDENTITY;
import static lombok.AccessLevel.PROTECTED;

@Entity
@Getter
@Table(name = "goal_cycles")
@NoArgsConstructor(access = PROTECTED)
public class GoalCycle extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "goal_id", nullable = false)
    private Goal goal;

    @Column(nullable = false)
    private int cycleNo;

    @Column(nullable = false)
    private LocalDate startDate;

    @Column(nullable = false)
    private LocalDate endDate;

    @Column(nullable = false)
    private int verifiedCount;

    @Enumerated(STRING)
    @Column(nullable = false)
    private CycleResult result;

    @Column
    private LocalDateTime decidedAt;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "battle_id")
    private PenaltyBattle battle;
}
