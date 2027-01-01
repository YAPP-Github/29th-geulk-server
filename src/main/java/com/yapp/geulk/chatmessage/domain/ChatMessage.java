package com.yapp.geulk.chatmessage.domain;

import com.yapp.geulk.global.common.BaseTimeEntity;
import com.yapp.geulk.goalverification.domain.GoalVerification;
import com.yapp.geulk.penaltybattle.domain.PenaltyBattle;
import com.yapp.geulk.room.domain.Room;
import com.yapp.geulk.roommember.domain.RoomMember;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;

import static jakarta.persistence.EnumType.STRING;
import static jakarta.persistence.FetchType.LAZY;
import static jakarta.persistence.GenerationType.IDENTITY;
import static lombok.AccessLevel.PROTECTED;

@Entity
@Getter
@Table(name = "chat_messages")
@NoArgsConstructor(access = PROTECTED)
public class ChatMessage extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "sender_id")
    private RoomMember sender;

    @Enumerated(STRING)
    @Column(nullable = false)
    private ChatMessageType type;

    @Column
    private String content;

    @Column
    private String imageKey;

    @Column
    private String audioKey;

    @Column
    private String emojiCode;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "anchor_message_id")
    private ChatMessage anchorMessage;

    @Column(name = "offset_x")
    private Double offsetX;

    @Column(name = "offset_y")
    private Integer offsetY;

    @Column
    private Double widthRatio;

    @Column
    private Double aspectRatio;

    @OneToOne(fetch = LAZY)
    @JoinColumn(name = "verification_id")
    private GoalVerification verification;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "battle_id")
    private PenaltyBattle battle;

    @Column
    private LocalDateTime deletedAt;
}
