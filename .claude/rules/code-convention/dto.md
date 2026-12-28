---
description: 요청, 응답 DTO 규칙. 이름, 검증 어노테이션
paths:
  - "src/main/java/**/dto/**/*.java"
---

# DTO 컨벤션

- record로 만든다
- 요청은 `{동작}{대상}Request`(`CreateRoomRequest`), 응답은 `{대상}Response`(`RoomResponse`)로 짓는다
- 요청 형식은 Bean Validation 어노테이션으로 검증한다
- 시각은 `LocalDateTime`, 날짜는 `LocalDate`로 둔다. 문자열로 바꿔 담지 않는다

```java
public record CreateRoomRequest(
        @NotBlank String name,
        String penaltyContent,
        @Min(1) @Max(10) Integer penaltyThreshold
) {}
```
