package com.yapp.geulk.room.service;

import com.yapp.geulk.global.common.KoreanTime;
import com.yapp.geulk.member.domain.Member;
import com.yapp.geulk.member.repository.MemberRepository;
import com.yapp.geulk.penaltybattle.domain.PenaltyBattle;
import com.yapp.geulk.penaltybattle.repository.PenaltyBattleRepository;
import com.yapp.geulk.room.domain.Room;
import com.yapp.geulk.room.dto.request.CreateRoomRequest;
import com.yapp.geulk.room.dto.response.RoomResponse;
import com.yapp.geulk.room.repository.RoomRepository;
import com.yapp.geulk.room.support.InviteCodeProvider;
import com.yapp.geulk.roommember.domain.RoomMember;
import com.yapp.geulk.roommember.repository.RoomMemberRepository;
import java.time.LocalDateTime;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
public class RoomService {

    private final RoomRepository roomRepository;
    private final RoomMemberRepository roomMemberRepository;
    private final PenaltyBattleRepository penaltyBattleRepository;
    private final MemberRepository memberRepository;

    private final InviteCodeProvider inviteCodeProvider;
    private final KoreanTime koreanTime;

    @Transactional
    public RoomResponse createRoom(
            Long memberId,
            CreateRoomRequest request
    ) {
        Member member = memberRepository.getReferenceById(memberId);
        LocalDateTime now = koreanTime.now();

        Room room = Room.create(
                request.name(),
                createUniqueInviteCode(),
                request.penaltyContent(),
                request.penaltyThreshold()
        );
        roomRepository.save(room);

        RoomMember host = RoomMember.createHost(room, member, now);
        roomMemberRepository.save(host);

        if (room.hasPenalty()) {
            PenaltyBattle firstBattle = PenaltyBattle.createFirst(room, now);
            penaltyBattleRepository.save(firstBattle);
        }

        return RoomResponse.from(room);
    }

    private String createUniqueInviteCode() {
        String inviteCode = inviteCodeProvider.createInviteCode();
        while (roomRepository.existsByInviteCode(inviteCode)) {
            inviteCode = inviteCodeProvider.createInviteCode();
        }
        return inviteCode;
    }
}
