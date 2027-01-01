---
description: 요청, 응답 DTO 규칙. 패키지, 이름, 생성, 검증
paths:
  - "src/main/java/**/dto/**/*.java"
---

# DTO 컨벤션

- record로 만든다
- 시각은 `LocalDateTime`, 날짜는 `LocalDate`로 둔다. 문자열로 바꿔 담지 않는다

## 패키지

`dto` 바로 아래에 두지 않고 셋으로 나눈다. 넣을 클래스가 생길 때만 만든다.

- `dto/request`: API 요청 본문. `{동작}{대상}Request` (`CreateRoomRequest`)
- `dto/response`: API 응답 본문. `{대상}Response` (`RoomResponse`)
- `dto/internal`: 내부 로직에서만 주고받는 값. API로 내보내지 않고, 이름에 `Request`나 `Response`를 붙이지 않는다

## 생성

- `response`와 `internal`은 `@Builder(access = AccessLevel.PRIVATE)`를 붙이고 정적 팩토리로만 만든다. 팩토리 안에서도 `new`를 쓰지 않고 빌더로 채운다
- 팩토리 이름은 객체 하나를 바꿔 담으면 `from`, 값 여러 개를 모으면 `of`다
- `request`는 JSON에서 만들어지므로 빌더와 팩토리를 두지 않는다
- `global`의 `ErrorResponse`, `CursorResponse`도 같은 방식으로 만든다

## 문서화와 검증

- 응답 필드에는 `@Schema`를 붙인다. 항상 값이 있으면 `requiredMode = Schema.RequiredMode.REQUIRED`를 적고, 이름만으로 모호하면 `description`을 적는다
- 요청 형식은 Bean Validation 어노테이션으로 검증한다

## 모양

- 필드가 1개여도 줄을 나누고, 어노테이션은 필드 윗줄에 하나씩 둔다. 필드 사이는 한 줄 띄운다
- `@Schema`의 속성이 2개 이상이면 줄마다 하나씩 쓴다
- 본문이 없으면 `) {}`로 끝낸다. 본문이 있으면 `) {` 다음에 빈 줄 없이 바로 쓴다

```java
public record CreateRoomRequest(
        @NotBlank
        String name,

        String penaltyContent,

        @Min(1)
        @Max(10)
        Integer penaltyThreshold
) {}

@Builder(access = AccessLevel.PRIVATE)
public record TokenResponse(
        @Schema(
                description = "API 요청에 쓰는 토큰",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        String accessToken,

        @Schema(
                description = "재발급에 쓰는 토큰",
                requiredMode = Schema.RequiredMode.REQUIRED
        )
        String refreshToken
) {
    public static TokenResponse of(
            String accessToken,
            String refreshToken
    ) {
        return TokenResponse.builder()
                .accessToken(accessToken)
                .refreshToken(refreshToken)
                .build();
    }
}
```
