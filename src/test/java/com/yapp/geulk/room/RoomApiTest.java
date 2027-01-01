package com.yapp.geulk.room;

import com.jayway.jsonpath.JsonPath;
import com.yapp.geulk.TestcontainersConfiguration;
import com.yapp.geulk.auth.support.AccessTokenProvider;
import com.yapp.geulk.global.error.ErrorCode;
import com.yapp.geulk.member.domain.Member;
import com.yapp.geulk.member.repository.MemberRepository;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.jdbc.core.JdbcTemplate;
import org.springframework.mock.web.MockHttpServletResponse;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import static com.yapp.geulk.global.error.ErrorCode.AUTH_UNAUTHORIZED;
import static com.yapp.geulk.global.error.ErrorCode.COMMON_INVALID_REQUEST;
import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;

@Tag("integration")
@Import(TestcontainersConfiguration.class)
@AutoConfigureMockMvc
@SpringBootTest
class RoomApiTest {

    private static final LocalDateTime NOW = LocalDateTime.of(2026, 12, 30, 12, 0);

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private JdbcTemplate jdbcTemplate;

    @Autowired
    private MemberRepository memberRepository;

    @Autowired
    private AccessTokenProvider accessTokenProvider;

    private Long memberId;

    @BeforeEach
    void setUp() {
        memberId = memberRepository.save(Member.create(NOW)).getId();
    }

    @Test
    @DisplayName("방을 만들면 201과 초대 코드를 받고 만든 사람이 방장으로 저장된다")
    void createRoom() throws Exception {
        MockHttpServletResponse response = createRoom("{\"name\": \"운동방\"}");

        assertThat(response.getStatus()).isEqualTo(201);
        assertThat(this.<String>read(response, "$.name")).isEqualTo("운동방");
        assertThat(this.<String>read(response, "$.inviteCode")).matches("[A-Za-z0-9]{8}");
        assertThat(this.<String>read(response, "$.imageUrl")).isNull();

        Map<String, Object> savedHost = jdbcTemplate.queryForMap(
                "SELECT member_id, role, status FROM room_members WHERE room_id = ?",
                readRoomId(response)
        );
        assertThat(savedHost)
                .containsEntry("member_id", memberId)
                .containsEntry("role", "HOST")
                .containsEntry("status", "JOINED");
    }

    @Test
    @DisplayName("벌칙과 함께 만들면 벌칙이 응답에 담기고 1회차 배틀이 저장된다")
    void createRoomWithPenalty() throws Exception {
        MockHttpServletResponse response = createRoom(
                "{\"name\": \"운동방\", \"penaltyContent\": \"커피 사기\", \"penaltyThreshold\": 3}"
        );

        assertThat(response.getStatus()).isEqualTo(201);
        assertThat(this.<String>read(response, "$.penaltyContent")).isEqualTo("커피 사기");
        assertThat(this.<Integer>read(response, "$.penaltyThreshold")).isEqualTo(3);
        assertThat(findBattleNos(response)).containsExactly(1);
    }

    @Test
    @DisplayName("벌칙 없이 만들면 배틀이 저장되지 않는다")
    void createRoomWithoutPenalty() throws Exception {
        MockHttpServletResponse response = createRoom("{\"name\": \"운동방\"}");

        assertThat(response.getStatus()).isEqualTo(201);
        assertThat(this.<String>read(response, "$.penaltyContent")).isNull();
        assertThat(this.<Integer>read(response, "$.penaltyThreshold")).isNull();
        assertThat(findBattleNos(response)).isEmpty();
    }

    @ParameterizedTest(name = "{0}회")
    @ValueSource(ints = {1, 10})
    @DisplayName("이름 20자, 벌칙 내용 50자, 발동 기준 1회와 10회까지 만들 수 있다")
    void createRoomWithinLimits(int penaltyThreshold) throws Exception {
        MockHttpServletResponse response = createRoom(
                "{\"name\": \"%s\", \"penaltyContent\": \"%s\", \"penaltyThreshold\": %d}"
                        .formatted("가".repeat(20), "가".repeat(50), penaltyThreshold)
        );

        assertThat(response.getStatus()).isEqualTo(201);
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {
            "{}",
            "{\"name\": \"\"}",
            "{\"name\": \"  \"}",
            "{\"name\": \"가나다라마바사아자차가나다라마바사아자차가\"}"
    })
    @DisplayName("이름이 없거나 공백뿐이거나 21자면 400을 반환한다")
    void invalidName(String body) throws Exception {
        assertError(createRoom(body), COMMON_INVALID_REQUEST);
    }

    @ParameterizedTest(name = "{0}회")
    @ValueSource(ints = {0, 11})
    @DisplayName("발동 기준이 1~10회를 벗어나면 400을 반환한다")
    void invalidPenaltyThreshold(int penaltyThreshold) throws Exception {
        MockHttpServletResponse response = createRoom(
                "{\"name\": \"운동방\", \"penaltyContent\": \"커피 사기\", \"penaltyThreshold\": %d}"
                        .formatted(penaltyThreshold)
        );

        assertError(response, COMMON_INVALID_REQUEST);
    }

    @Test
    @DisplayName("벌칙 내용이 51자면 400을 반환한다")
    void tooLongPenaltyContent() throws Exception {
        MockHttpServletResponse response = createRoom(
                "{\"name\": \"운동방\", \"penaltyContent\": \"%s\", \"penaltyThreshold\": 3}"
                        .formatted("가".repeat(51))
        );

        assertError(response, COMMON_INVALID_REQUEST);
    }

    @ParameterizedTest(name = "{0}")
    @ValueSource(strings = {
            "{\"name\": \"운동방\", \"penaltyContent\": \"커피 사기\"}",
            "{\"name\": \"운동방\", \"penaltyThreshold\": 3}",
            "{\"name\": \"운동방\", \"penaltyContent\": \"  \", \"penaltyThreshold\": 3}",
            "{\"name\": \"운동방\", \"penaltyContent\": \"  \"}"
    })
    @DisplayName("벌칙 내용과 발동 기준 중 하나만 있거나 내용이 공백뿐이면 400을 반환한다")
    void unpairedPenalty(String body) throws Exception {
        assertError(createRoom(body), COMMON_INVALID_REQUEST);
    }

    @Test
    @DisplayName("access 토큰이 없으면 401을 반환한다")
    void unauthorized() throws Exception {
        assertError(perform(createRoomRequest("{\"name\": \"운동방\"}")), AUTH_UNAUTHORIZED);
    }

    private MockHttpServletResponse createRoom(String body) throws Exception {
        String accessToken = accessTokenProvider.createAccessToken(memberId);
        return perform(createRoomRequest(body).header(HttpHeaders.AUTHORIZATION, "Bearer " + accessToken));
    }

    private MockHttpServletRequestBuilder createRoomRequest(String body) {
        return post("/api/v1/rooms")
                .contentType(MediaType.APPLICATION_JSON)
                .content(body);
    }

    private MockHttpServletResponse perform(MockHttpServletRequestBuilder request) throws Exception {
        return mockMvc.perform(request).andReturn().getResponse();
    }

    private <T> T read(
            MockHttpServletResponse response,
            String path
    ) throws Exception {
        return JsonPath.read(response.getContentAsString(), path);
    }

    private Long readRoomId(MockHttpServletResponse response) throws Exception {
        return this.<Number>read(response, "$.id").longValue();
    }

    private List<Integer> findBattleNos(MockHttpServletResponse response) throws Exception {
        return jdbcTemplate.queryForList(
                "SELECT battle_no FROM penalty_battles WHERE room_id = ?",
                Integer.class,
                readRoomId(response)
        );
    }

    private void assertError(
            MockHttpServletResponse response,
            ErrorCode errorCode
    ) throws Exception {
        assertThat(response.getStatus()).isEqualTo(errorCode.getStatus().value());
        assertThat(this.<String>read(response, "$.code")).isEqualTo(errorCode.name());
    }
}
