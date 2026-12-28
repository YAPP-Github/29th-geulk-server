---
description: 패키지 구조와 소스, 테스트, 설정 파일 위치
paths:
  - "src/**"
---

# 프로젝트 구조

## 위치

- 루트 패키지: `com.yapp.geulk` (진입점 `GeulkApplication`)
- 소스: `src/main/java/com/yapp/geulk`, 테스트: `src/test/java/com/yapp/geulk`. 테스트는 소스와 같은 패키지에 둔다
- 설정: `src/main/resources/application.yml`에 공통값, `application-{local|dev|prod}.yml`에 프로필별 값을 둔다
- 비밀값은 yml에 적지 않고 환경 변수(`${DB_URL}` 등)로 받는다. 기본값은 local 프로필에만 둔다

## 패키지

도메인별로 나눈다. 아직 없는 패키지는 그 도메인을 처음 구현하는 이슈에서 만든다.

```
com.yapp.geulk
├─ member/        회원, 소셜 계정
├─ room/          방, 방 멤버, 초대 링크
├─ goal/          목표, 주기
├─ verification/  인증, 인증 사진
├─ message/       채팅 메시지, 이모지 반응
├─ scratch/       긁기
├─ battle/        벌칙 배틀, 당첨
├─ notification/  알림, 알림 설정, 기기 토큰
└─ global/        config, error, response, auth, common
```

- 도메인 패키지 안은 `controller`, `service`, `repository`, `domain`, `dto`로 나눈다
- `global`에는 여러 도메인이 함께 쓰는 코드만 둔다
