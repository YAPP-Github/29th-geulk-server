---
description: Entity와 도메인 객체 규칙. 테이블 매핑, 연관관계, 상태 변경
paths:
  - "src/main/java/**/domain/**/*.java"
---

# Domain 컨벤션

## 매핑

- `@Entity`, `@Getter`, `@NoArgsConstructor(access = AccessLevel.PROTECTED)`를 붙인다
- 테이블 이름은 복수형 snake_case로 짓고 `@Table`에 명시한다 (`@Table(name = "room_members")`)
- PK는 `Long` + `GenerationType.IDENTITY`다
- `BaseTimeEntity`를 상속한다. `created_at`, `updated_at`은 JPA Auditing이 채우므로 직접 넣지 않는다
- enum은 `@Enumerated(EnumType.STRING)`으로 저장한다
- 연관관계는 `@ManyToOne(fetch = FetchType.LAZY)`가 기본이다. 양방향은 필요할 때만 쓴다

## 상태 변경

- setter 대신 의도가 드러나는 메서드를 둔다
- 바꿀 수 있는 상태인지는 도메인 메서드 안에서 판단하고, 아니면 `RestApiException`을 던진다

```java
public void close() {
    if (status == RoomStatus.CLOSED) {
        throw new RestApiException(ErrorCode.ROOM_ALREADY_CLOSED);
    }
    status = RoomStatus.CLOSED;
    closedAt = Instant.now();
}
```
