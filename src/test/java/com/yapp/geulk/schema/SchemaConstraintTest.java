package com.yapp.geulk.schema;

import com.yapp.geulk.TestcontainersConfiguration;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Collections;
import org.assertj.core.api.ThrowableAssert.ThrowingCallable;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.jdbc.core.JdbcTemplate;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

@Tag("integration")
@Import(TestcontainersConfiguration.class)
@DataJpaTest
class SchemaConstraintTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 28, 12, 0);
    private static final LocalDate TODAY = LocalDate.of(2026, 12, 28);

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Test
    @DisplayName("같은 소셜 계정은 한 번만 등록된다")
    void socialAccount() {
        insertSocialAccount("APPLE", "same");
        insertSocialAccount("KAKAO", "same");

        assertViolates(
                "uk_social_accounts_provider_provider_user",
                () -> insertSocialAccount("APPLE", "same")
        );
    }

    @Test
    @DisplayName("같은 방에 같은 회원이 두 번 들어갈 수 없다")
    void roomMember() {
        Long roomId = insertRoom();
        Long memberId = insertMember();
        insertRoomMember(roomId, memberId);

        assertViolates("uk_room_members_room_member", () -> insertRoomMember(roomId, memberId));
    }

    @Test
    @DisplayName("방의 유효한 초대 링크는 1개다")
    void activeInviteLink() {
        Long roomId = insertRoom();
        insertInviteLink(roomId, "first");

        assertViolates("uk_invite_links_active_room", () -> insertInviteLink(roomId, "second"));
    }

    @Test
    @DisplayName("무효가 된 초대 링크가 있으면 새로 만들 수 있다")
    void revokedInviteLink() {
        Long roomId = insertRoom();
        insertInviteLink(roomId, "first");
        jdbcTemplate.update("UPDATE invite_links SET revoked_at = now()");

        assertThatCode(() -> insertInviteLink(roomId, "second")).doesNotThrowAnyException();
    }

    @Test
    @DisplayName("방 멤버당 목표는 1개다")
    void goal() {
        Long roomMemberId = insertRoomMember(insertRoom(), insertMember());
        insertGoal(roomMemberId, 3, 2);

        assertViolates("uk_goals_room_member", () -> insertGoal(roomMemberId, 1, 1));
    }

    @ParameterizedTest(name = "{0}일")
    @ValueSource(ints = {1, 30})
    @DisplayName("주기는 1일과 30일까지 등록된다")
    void cycleDaysWithinRange(int cycleDays) {
        Long roomMemberId = insertRoomMember(insertRoom(), insertMember());

        assertThatCode(() -> insertGoal(roomMemberId, cycleDays, cycleDays))
                .doesNotThrowAnyException();
    }

    @Test
    @DisplayName("주기는 30일을 넘을 수 없다")
    void cycleDaysOverRange() {
        Long roomMemberId = insertRoomMember(insertRoom(), insertMember());

        assertViolates("ck_goals_cycle_days", () -> insertGoal(roomMemberId, 31, 1));
    }

    @Test
    @DisplayName("주기는 0일일 수 없다")
    void zeroCycleDays() {
        Long roomMemberId = insertRoomMember(insertRoom(), insertMember());

        // 인증 횟수 제약도 함께 어기므로 어느 제약이 먼저 걸리는지는 확인하지 않는다
        assertThatThrownBy(() -> insertGoal(roomMemberId, 0, 1))
                .isInstanceOf(DataIntegrityViolationException.class);
    }

    @ParameterizedTest(name = "{0}일에 {1}회")
    @CsvSource({"3, 0", "3, 4"})
    @DisplayName("인증 횟수는 1회부터 주기 일수까지다")
    void requiredCount(
            int cycleDays,
            int requiredCount
    ) {
        Long roomMemberId = insertRoomMember(insertRoom(), insertMember());

        assertViolates(
                "ck_goals_required_count",
                () -> insertGoal(roomMemberId, cycleDays, requiredCount)
        );
    }

    @ParameterizedTest(name = "{0}회")
    @ValueSource(ints = {0, 11})
    @DisplayName("벌칙 발동 기준은 1~10회다")
    void penaltyThreshold(int threshold) {
        assertViolates("ck_rooms_penalty_threshold", () -> insertRoom("커피 사기", threshold));
    }

    @ParameterizedTest(name = "내용 {0}, 기준 {1}")
    @CsvSource({"커피 사기,", ", 3"})
    @DisplayName("벌칙 내용과 발동 기준은 함께 있어야 한다")
    void penaltyPair(
            String content,
            Integer threshold
    ) {
        assertViolates("ck_rooms_penalty_pair", () -> insertRoom(content, threshold));
    }

    @Test
    @DisplayName("하루 유효 인증은 1건이다")
    void dailyVerification() {
        Long goalId = insertGoal(insertRoomMember(insertRoom(), insertMember()), 3, 2);
        Long cycleId = insertGoalCycle(goalId);
        insertVerification(goalId, cycleId);

        assertViolates("uk_verifications_goal_date", () -> insertVerification(goalId, cycleId));
    }

    @Test
    @DisplayName("인증을 삭제하면 같은 날 다시 등록할 수 있다")
    void verifyAgainAfterDeletion() {
        Long goalId = insertGoal(insertRoomMember(insertRoom(), insertMember()), 3, 2);
        Long cycleId = insertGoalCycle(goalId);
        insertVerification(goalId, cycleId);
        jdbcTemplate.update("UPDATE verifications SET deleted_at = now()");

        assertThatCode(() -> insertVerification(goalId, cycleId)).doesNotThrowAnyException();
    }

    @ParameterizedTest(name = "{0}번째")
    @ValueSource(ints = {0, 4})
    @DisplayName("인증 사진 순서는 1~3이다")
    void photoSortOrder(int sortOrder) {
        Long goalId = insertGoal(insertRoomMember(insertRoom(), insertMember()), 3, 2);
        Long verificationId = insertVerification(goalId, insertGoalCycle(goalId));

        assertViolates(
                "ck_verification_photos_sort_order",
                () ->
                        insert(
                                "verification_photos",
                                "verification_id, image_url, sort_order",
                                verificationId,
                                "1.jpg",
                                sortOrder
                        )
        );
    }

    @Test
    @DisplayName("같은 메시지에 같은 이모지로 두 번 반응할 수 없다")
    void emojiReaction() {
        Long roomId = insertRoom();
        Long roomMemberId = insertRoomMember(roomId, insertMember());
        Long messageId = insertMessage(roomId, roomMemberId);
        insertEmojiReaction(messageId, roomMemberId, "HEART");
        insertEmojiReaction(messageId, roomMemberId, "LAUGH");

        assertViolates(
                "uk_emoji_reactions_message_room_member_emoji_type",
                () -> insertEmojiReaction(messageId, roomMemberId, "HEART")
        );
    }

    @Test
    @DisplayName("메시지당 긁기는 1개다")
    void scratch() {
        Long roomId = insertRoom();
        Long senderId = insertRoomMember(roomId, insertMember());
        Long receiverId = insertRoomMember(roomId, insertMember());
        Long goalId = insertGoal(receiverId, 3, 2);
        Long messageId = insertMessage(roomId, senderId);
        insertScratch(messageId, senderId, receiverId, goalId);

        assertViolates(
                "uk_scratches_message",
                () -> insertScratch(messageId, senderId, receiverId, goalId)
        );
    }

    private Long insertMember() {
        return insert("members", "last_active_at", NOW);
    }

    private Long insertSocialAccount(
            String provider,
            String providerUserId
    ) {
        return insert(
                "social_accounts",
                "member_id, provider, provider_user_id",
                insertMember(),
                provider,
                providerUserId
        );
    }

    private Long insertRoom() {
        return insertRoom(null, null);
    }

    private Long insertRoom(
            String penaltyContent,
            Integer penaltyThreshold
    ) {
        return insert(
                "rooms",
                "name, status, penalty_content, penalty_threshold",
                "방",
                "ACTIVE",
                penaltyContent,
                penaltyThreshold
        );
    }

    private Long insertRoomMember(
            Long roomId,
            Long memberId
    ) {
        return insert(
                "room_members",
                "room_id, member_id, role, status, joined_at, chat_push_enabled",
                roomId,
                memberId,
                "MEMBER",
                "JOINED",
                NOW,
                true
        );
    }

    private Long insertInviteLink(
            Long roomId,
            String code
    ) {
        return insert("invite_links", "room_id, code", roomId, code);
    }

    private Long insertGoal(
            Long roomMemberId,
            int cycleDays,
            int requiredCount
    ) {
        return insert(
                "goals",
                "room_member_id, title, cycle_days, required_count, start_date",
                roomMemberId,
                "목표",
                cycleDays,
                requiredCount,
                TODAY
        );
    }

    private Long insertGoalCycle(Long goalId) {
        return insert(
                "goal_cycles",
                "goal_id, cycle_no, start_date, end_date, verified_count, result",
                goalId,
                1,
                TODAY,
                TODAY.plusDays(2),
                0,
                "IN_PROGRESS"
        );
    }

    private Long insertVerification(
            Long goalId,
            Long goalCycleId
    ) {
        return insert(
                "verifications",
                "goal_id, goal_cycle_id, verified_date",
                goalId,
                goalCycleId,
                TODAY
        );
    }

    private Long insertMessage(
            Long roomId,
            Long senderId
    ) {
        return insert(
                "messages", "room_id, sender_id, type, content", roomId, senderId, "TEXT", "안녕"
        );
    }

    private Long insertEmojiReaction(
            Long messageId,
            Long roomMemberId,
            String emojiType
    ) {
        return insert(
                "emoji_reactions",
                "message_id, room_member_id, emoji_type",
                messageId,
                roomMemberId,
                emojiType
        );
    }

    private Long insertScratch(
            Long messageId,
            Long senderId,
            Long receiverId,
            Long goalId
    ) {
        return insert(
                "scratches",
                "message_id, sender_id, receiver_id, goal_id",
                messageId,
                senderId,
                receiverId,
                goalId
        );
    }

    private Long insert(
            String table,
            String columns,
            Object... values
    ) {
        String placeholders = String.join(", ", Collections.nCopies(values.length, "?"));
        String sql =
                "INSERT INTO %s (%s, created_at, updated_at) VALUES (%s, now(), now()) RETURNING id"
                        .formatted(table, columns, placeholders);
        return jdbcTemplate.queryForObject(sql, Long.class, values);
    }

    private void assertViolates(
            String constraintName,
            ThrowingCallable action
    ) {
        assertThatThrownBy(action)
                .isInstanceOf(DataIntegrityViolationException.class)
                .rootCause()
                .hasMessageContaining("\"" + constraintName + "\"");
    }
}
