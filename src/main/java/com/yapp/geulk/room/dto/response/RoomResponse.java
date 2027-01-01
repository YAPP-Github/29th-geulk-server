package com.yapp.geulk.room.dto.response;

import com.yapp.geulk.room.domain.Room;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AccessLevel;
import lombok.Builder;

@Builder(access = AccessLevel.PRIVATE)
public record RoomResponse(
        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        Long id,

        @Schema(requiredMode = Schema.RequiredMode.REQUIRED)
        String name,

        @Schema(description = "방 이미지 주소. null이면 기본 이미지")
        String imageUrl,

        @Schema(
                description = "초대 링크에 넣는 코드. 영숫자 8자",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        String inviteCode,

        @Schema(description = "공통 벌칙 내용. 벌칙이 없는 방은 null")
        String penaltyContent,

        @Schema(description = "벌칙 발동 기준(미달성 횟수). 벌칙이 없는 방은 null")
        Integer penaltyThreshold
) {
    public static RoomResponse from(Room room) {
        return RoomResponse.builder()
                .id(room.getId())
                .name(room.getName())
                .imageUrl(room.getImageUrl())
                .inviteCode(room.getInviteCode())
                .penaltyContent(room.getPenaltyContent())
                .penaltyThreshold(room.getPenaltyThreshold())
                .build();
    }
}
