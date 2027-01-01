package com.yapp.geulk.room.service;

import com.yapp.geulk.global.common.KoreanTime;
import com.yapp.geulk.member.domain.Member;
import com.yapp.geulk.member.repository.MemberRepository;
import com.yapp.geulk.penaltybattle.domain.PenaltyBattle;
import com.yapp.geulk.penaltybattle.repository.PenaltyBattleRepository;
import com.yapp.geulk.room.domain.Room;
import com.yapp.geulk.room.domain.RoomStatus;
import com.yapp.geulk.room.dto.request.CreateRoomRequest;
import com.yapp.geulk.room.dto.response.RoomResponse;
import com.yapp.geulk.room.repository.RoomRepository;
import com.yapp.geulk.room.support.InviteCodeProvider;
import com.yapp.geulk.roommember.domain.RoomMember;
import com.yapp.geulk.roommember.domain.RoomMemberRole;
import com.yapp.geulk.roommember.domain.RoomMemberStatus;
import com.yapp.geulk.roommember.repository.RoomMemberRepository;
import java.time.LocalDateTime;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.BDDMockito.given;
import static org.mockito.BDDMockito.then;

@ExtendWith(MockitoExtension.class)
class RoomServiceTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 30, 12, 0);
    private static final Long MEMBER_ID = 1L;
    private static final String INVITE_CODE = "aB3dE6gH";
    private static final CreateRoomRequest REQUEST = new CreateRoomRequest("운동방", null, null);
    private static final CreateRoomRequest PENALTY_REQUEST = new CreateRoomRequest("운동방", "커피 사기", 3);

    @Mock
    private RoomRepository roomRepository;

    @Mock
    private RoomMemberRepository roomMemberRepository;

    @Mock
    private PenaltyBattleRepository penaltyBattleRepository;

    @Mock
    private MemberRepository memberRepository;

    @Mock
    private InviteCodeProvider inviteCodeProvider;

    @Mock
    private KoreanTime koreanTime;

    @InjectMocks
    private RoomService roomService;

    private Member member;

    @BeforeEach
    void setUp() {
        member = Member.create(NOW);
        given(memberRepository.getReferenceById(MEMBER_ID)).willReturn(member);
        given(inviteCodeProvider.createInviteCode()).willReturn(INVITE_CODE);
        given(koreanTime.now()).willReturn(NOW);
    }

    @Test
    @DisplayName("방과 방장 멤버가 저장된다")
    void createRoom() {
        roomService.createRoom(MEMBER_ID, REQUEST);

        Room savedRoom = captureSavedRoom();
        assertThat(savedRoom.getName()).isEqualTo("운동방");
        assertThat(savedRoom.getInviteCode()).isEqualTo(INVITE_CODE);
        assertThat(savedRoom.getStatus()).isEqualTo(RoomStatus.ACTIVE);

        ArgumentCaptor<RoomMember> captor = ArgumentCaptor.forClass(RoomMember.class);
        then(roomMemberRepository).should().save(captor.capture());
        RoomMember savedHost = captor.getValue();
        assertThat(savedHost.getRoom()).isSameAs(savedRoom);
        assertThat(savedHost.getMember()).isSameAs(member);
        assertThat(savedHost.getRole()).isEqualTo(RoomMemberRole.HOST);
        assertThat(savedHost.getStatus()).isEqualTo(RoomMemberStatus.JOINED);
        assertThat(savedHost.isChatPushEnabled()).isTrue();
        assertThat(savedHost.getJoinedAt()).isEqualTo(NOW);
    }

    @Test
    @DisplayName("벌칙 없이 만들면 벌칙 두 값이 null이고 배틀을 저장하지 않는다")
    void createRoomWithoutPenalty() {
        RoomResponse response = roomService.createRoom(MEMBER_ID, REQUEST);

        Room savedRoom = captureSavedRoom();
        assertThat(savedRoom.getPenaltyContent()).isNull();
        assertThat(savedRoom.getPenaltyThreshold()).isNull();
        assertThat(response.penaltyContent()).isNull();
        assertThat(response.penaltyThreshold()).isNull();
        then(penaltyBattleRepository).shouldHaveNoInteractions();
    }

    @Test
    @DisplayName("벌칙이 있으면 1회차 배틀이 저장된다")
    void createRoomWithPenalty() {
        RoomResponse response = roomService.createRoom(MEMBER_ID, PENALTY_REQUEST);

        assertThat(response.penaltyContent()).isEqualTo("커피 사기");
        assertThat(response.penaltyThreshold()).isEqualTo(3);

        ArgumentCaptor<PenaltyBattle> captor = ArgumentCaptor.forClass(PenaltyBattle.class);
        then(penaltyBattleRepository).should().save(captor.capture());
        PenaltyBattle savedBattle = captor.getValue();
        assertThat(savedBattle.getRoom()).isSameAs(captureSavedRoom());
        assertThat(savedBattle.getBattleNo()).isEqualTo(1);
        assertThat(savedBattle.getStartedAt()).isEqualTo(NOW);
        assertThat(savedBattle.getEndedAt()).isNull();
    }

    @Test
    @DisplayName("방 이름과 벌칙 내용의 앞뒤 공백을 빼고 저장한다")
    void stripNameAndPenaltyContent() {
        roomService.createRoom(MEMBER_ID, new CreateRoomRequest(" 운동방 ", " 커피 사기 ", 3));

        Room savedRoom = captureSavedRoom();
        assertThat(savedRoom.getName()).isEqualTo("운동방");
        assertThat(savedRoom.getPenaltyContent()).isEqualTo("커피 사기");
    }

    @Test
    @DisplayName("초대 코드가 이미 있으면 새 코드를 다시 만든다")
    void recreateInviteCodeWhenDuplicated() {
        given(inviteCodeProvider.createInviteCode()).willReturn(INVITE_CODE, "zY9xW8vU");
        given(roomRepository.existsByInviteCode(INVITE_CODE)).willReturn(true);

        RoomResponse response = roomService.createRoom(MEMBER_ID, REQUEST);

        assertThat(response.inviteCode()).isEqualTo("zY9xW8vU");
    }

    @Test
    @DisplayName("응답에 초대 코드가 담긴다")
    void respondInviteCode() {
        RoomResponse response = roomService.createRoom(MEMBER_ID, REQUEST);

        assertThat(response.inviteCode()).isEqualTo(INVITE_CODE);
    }

    private Room captureSavedRoom() {
        ArgumentCaptor<Room> captor = ArgumentCaptor.forClass(Room.class);
        then(roomRepository).should().save(captor.capture());
        return captor.getValue();
    }
}
