package com.yapp.geulk.battlewinner.domain;

import com.yapp.geulk.global.common.BaseTimeEntity;
import com.yapp.geulk.penaltybattle.domain.PenaltyBattle;
import com.yapp.geulk.roommember.domain.RoomMember;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;
import lombok.Getter;
import lombok.NoArgsConstructor;

import static jakarta.persistence.FetchType.LAZY;
import static jakarta.persistence.GenerationType.IDENTITY;
import static lombok.AccessLevel.PROTECTED;

@Entity
@Getter
@Table(name = "battle_winners")
@NoArgsConstructor(access = PROTECTED)
public class BattleWinner extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "battle_id", nullable = false)
    private PenaltyBattle battle;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "room_member_id", nullable = false)
    private RoomMember roomMember;

    @Column(nullable = false)
    private int missCount;
}
