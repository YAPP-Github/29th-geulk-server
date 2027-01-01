---
description: Service 레이어 규칙. 트랜잭션, 책임 범위, 검증 위치
paths:
  - "src/main/java/**/service/**/*.java"
---

# Service 컨벤션

- `@Service` + `@RequiredArgsConstructor`를 쓴다
- 트랜잭션은 Service에 건다. 변경은 `@Transactional`, 조회는 `@Transactional(readOnly = true)`다
- 조회, 도메인 메서드 호출, 저장을 조립만 한다. 상태를 바꿀 수 있는지는 도메인 객체가 판단한다
- 권한과 방 상태는 Service에서 검증한다
- Service끼리는 되도록 부르지 않는다. 단순 조회는 필요한 Repository를 직접 주입받는다
- 트랜잭션을 나눠야 하는 것처럼 여러 Service를 묶어야 하면 한 곳에서만 부른다. 묶이는 Service끼리는 서로 부르지 않는다 (`AuthService`가 `SocialAccountService`와 `TokenService`를 부른다)

```java
@Transactional
public void closeRoom(Long roomId) {
    Room room = roomRepository.findById(roomId)
            .orElseThrow(() -> new RestApiException(ErrorCode.ROOM_NOT_FOUND));
    room.close();
}
```
