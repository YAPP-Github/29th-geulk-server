package com.yapp.geulk.scratch.domain;

import com.yapp.geulk.chatmessage.domain.ChatMessage;
import com.yapp.geulk.global.common.BaseTimeEntity;
import com.yapp.geulk.goal.domain.Goal;
import com.yapp.geulk.roommember.domain.RoomMember;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.OneToOne;
import jakarta.persistence.Table;
import java.time.LocalDateTime;
import lombok.Getter;
import lombok.NoArgsConstructor;

import static jakarta.persistence.FetchType.LAZY;
import static jakarta.persistence.GenerationType.IDENTITY;
import static lombok.AccessLevel.PROTECTED;

@Entity
@Getter
@Table(name = "scratches")
@NoArgsConstructor(access = PROTECTED)
public class Scratch extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @OneToOne(fetch = LAZY)
    @JoinColumn(name = "message_id", nullable = false)
    private ChatMessage message;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "sender_id", nullable = false)
    private RoomMember sender;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "receiver_id", nullable = false)
    private RoomMember receiver;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "goal_id", nullable = false)
    private Goal goal;

    @Column
    private LocalDateTime readAt;
}
