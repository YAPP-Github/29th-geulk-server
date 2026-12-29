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

```java
@Transactional
public void closeRoom(Long roomId) {
    Room room =
            roomRepository
                    .findById(roomId)
                    .orElseThrow(() -> new RestApiException(ErrorCode.ROOM_NOT_FOUND));
    room.close();
}
```
