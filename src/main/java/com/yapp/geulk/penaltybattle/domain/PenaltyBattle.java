package com.yapp.geulk.penaltybattle.domain;

import com.yapp.geulk.global.common.BaseTimeEntity;
import com.yapp.geulk.room.domain.Room;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;

import static jakarta.persistence.FetchType.LAZY;
import static jakarta.persistence.GenerationType.IDENTITY;
import static lombok.AccessLevel.PROTECTED;

@Entity
@Getter
@Table(name = "penalty_battles")
@NoArgsConstructor(access = PROTECTED)
public class PenaltyBattle extends BaseTimeEntity {

    private static final int FIRST_BATTLE_NO = 1;

    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @Column(nullable = false)
    private int battleNo;

    @Column(nullable = false)
    private LocalDateTime startedAt;

    @Column
    private LocalDateTime endedAt;

    public static PenaltyBattle createFirst(
            Room room,
            LocalDateTime now
    ) {
        PenaltyBattle penaltyBattle = new PenaltyBattle();
        penaltyBattle.room = room;
        penaltyBattle.battleNo = FIRST_BATTLE_NO;
        penaltyBattle.startedAt = now;
        return penaltyBattle;
    }
}
