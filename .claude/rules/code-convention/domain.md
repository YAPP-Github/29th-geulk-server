---
description: Entity와 도메인 객체 규칙. 테이블 매핑, 연관관계, 상태 변경
paths:
  - "src/main/java/**/domain/**/*.java"
---

# Domain 컨벤션

## 매핑

- 클래스 어노테이션은 `@Entity`, `@Getter`, `@Table`, `@NoArgsConstructor(access = PROTECTED)` 순서로 붙인다
- `LAZY`, `IDENTITY`, `PROTECTED`는 static import로 쓴다. `EnumType.STRING`은 이름만으로 뜻이 모호해 그대로 쓴다
- 테이블 이름은 복수형 snake_case로 짓고 `@Table`에 명시한다 (`@Table(name = "room_members")`)
- PK는 `Long` + `IDENTITY`다
- `BaseTimeEntity`를 상속한다. `created_at`, `updated_at`은 JPA Auditing이 채우므로 직접 넣지 않는다
- PK를 뺀 모든 컬럼 필드에 `@Column`이나 `@JoinColumn`을 붙인다. NULL을 허용하지 않을 때만 `nullable = false`를 적는다.
- enum은 `@Enumerated(EnumType.STRING)`으로 저장한다
- 연관관계는 `@ManyToOne(fetch = LAZY)`가 기본이다. 양방향은 필요할 때만 쓴다
- FK에 유니크가 걸린 1:1은 FK를 가진 쪽에 `@OneToOne(fetch = LAZY)`를 둔다
- FK 컬럼 이름은 `@JoinColumn(name = "...")`에 명시한다
- 필드 이름이 대문자 한 글자로 끝나면 `@Column(name = "...")`을 적는다. `offsetX`는 자동으로 `offsetx`가 되어 `offset_x`와 어긋난다

## 생성

- 팩토리는 실제로 쓰는 기능을 만들 때 추가한다. 엔티티만 먼저 만들 때는 두지 않는다
- 정적 팩토리로만 만든다. 이름은 `create`로 시작하고, 종류마다 필요한 값이 다르면 나눈다 (`createText`, `createPhoto`)
- 상태, 회차 같은 초기값은 팩토리가 정한다. 현재 시각은 인자로 받는다

```java
public static InviteLink create(
        Room room,
        String code
) {
    InviteLink inviteLink = new InviteLink();
    inviteLink.room = room;
    inviteLink.code = code;
    return inviteLink;
}
```

## 상태 변경

- setter 대신 의도가 드러나는 메서드를 둔다
- 바꿀 수 있는 상태인지는 도메인 메서드 안에서 판단하고, 아니면 `RestApiException`을 던진다

```java
public void close(LocalDateTime now) {
    if (status == RoomStatus.CLOSED) {
        throw new RestApiException(ErrorCode.ROOM_ALREADY_CLOSED);
    }
    status = RoomStatus.CLOSED;
    closedAt = now;
}
```
