package com.yapp.geulk.goalverification.domain;

import com.yapp.geulk.global.common.BaseTimeEntity;
import com.yapp.geulk.goal.domain.Goal;
import com.yapp.geulk.goalcycle.domain.GoalCycle;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDate;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;

import static jakarta.persistence.FetchType.LAZY;
import static jakarta.persistence.GenerationType.IDENTITY;
import static lombok.AccessLevel.PROTECTED;

@Entity
@Getter
@Table(name = "goal_verifications")
@NoArgsConstructor(access = PROTECTED)
public class GoalVerification extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "goal_id", nullable = false)
    private Goal goal;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "goal_cycle_id", nullable = false)
    private GoalCycle goalCycle;

    @Column(nullable = false)
    private LocalDate verifiedDate;

    @Column
    private String caption;

    @Column
    private LocalDateTime deletedAt;
}
