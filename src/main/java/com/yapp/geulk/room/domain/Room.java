package com.yapp.geulk.room.domain;

import com.yapp.geulk.global.common.BaseTimeEntity;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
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
@Table(name = "rooms")
@NoArgsConstructor(access = PROTECTED)
public class Room extends BaseTimeEntity {

    @Id
    @GeneratedValue(strategy = IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String name;

    @Column
    private String imageUrl;

    @Column(nullable = false)
    private String inviteCode;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private RoomStatus status;

    @Column
    private String penaltyContent;

    @Column
    private Integer penaltyThreshold;

    @Column
    private LocalDateTime closedAt;

    public static Room create(
            String name,
            String inviteCode,
            String penaltyContent,
            Integer penaltyThreshold
    ) {
        Room room = new Room();
        room.name = name.strip();
        room.inviteCode = inviteCode;
        room.status = RoomStatus.ACTIVE;
        room.penaltyContent = penaltyContent == null ? null : penaltyContent.strip();
        room.penaltyThreshold = penaltyThreshold;
        return room;
    }

    public boolean hasPenalty() {
        return penaltyContent != null;
    }
}
