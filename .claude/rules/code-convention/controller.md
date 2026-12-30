---
description: Controller와 API 설계 규칙. 경로, 상태 코드, 응답 형식, 검증, 페이지네이션
paths:
  - "src/main/java/**/controller/**/*.java"
---

# Controller 컨벤션

## 경로

- RESTful 규칙을 따르고, 경로는 복수 명사와 kebab-case로 쓴다
- 버전은 경로로 구분한다 (`/api/v1/rooms`)
- 클래스의 어노테이션은 `@RequestMapping`을 클래스 선언 바로 위에 둔다

## 응답

- 성공 응답은 감싸지 않고 데이터를 그대로 내려준다. `{ code, message, data }` 같은 래퍼를 만들지 않는다
- 성공과 실패는 HTTP 상태 코드로 구분한다
- 날짜와 시각은 ISO-8601로 응답한다. 시각은 한국 시간이고 시간대 표시가 없다 (`2026-12-28T00:30:00`)

## 검증

- 요청 형식은 `@Valid`로 검증한다. 실패하면 고정 문구로 응답하므로 어노테이션에 메시지를 적지 않는다
- 권한과 방 상태처럼 데이터를 조회해야 아는 조건은 Service에서 검증한다

## 페이지네이션

- 피드, 알림, 받은 긁기처럼 계속 쌓이는 목록은 cursor로 페이징한다. offset 페이징을 쓰지 않는다
- 요청은 `@Valid @ParameterObject CursorRequest`로 받는다. `cursor`는 앞 페이지 마지막 항목의 id이고, `size`는 1~50, 기본 20이다
- 응답은 `CursorResponse<T>`(`items`, `nextCursor`)로 내려준다. 다음 페이지가 없으면 `nextCursor`가 null이다

## 예시

```java
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/v1/rooms")
public class RoomController {

    private final RoomService roomService;

    @PostMapping
    public ResponseEntity<RoomResponse> createRoom(@Valid @RequestBody CreateRoomRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(roomService.createRoom(request));
    }
}
```
