package com.yapp.geulk.roommember.domain;

import com.yapp.geulk.chatmessage.domain.ChatMessage;
import com.yapp.geulk.global.common.BaseTimeEntity;
import com.yapp.geulk.member.domain.Member;
import com.yapp.geulk.room.domain.Room;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "room_members")
@NoArgsConstructor(access = PROTECTED)
public class RoomMember extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "room_id", nullable = false)
    private Room room;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "member_id", nullable = false)
    private Member member;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoomMemberRole role;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoomMemberStatus status;

    @Column(nullable = false)
    private LocalDateTime joinedAt;

    @Column
    private LocalDateTime leftAt;

    @Column(nullable = false)
    private boolean chatPushEnabled;

    @ManyToOne(fetch = LAZY)
    @JoinColumn(name = "last_read_message_id")
    private ChatMessage lastReadMessage;

    public static RoomMember createHost(
            Room room,
            Member member,
            LocalDateTime now
    ) {
        RoomMember roomMember = new RoomMember();
        roomMember.room = room;
        roomMember.member = member;
        roomMember.role = RoomMemberRole.HOST;
        roomMember.status = RoomMemberStatus.JOINED;
        roomMember.joinedAt = now;
        roomMember.chatPushEnabled = true;
        return roomMember;
    }
}
