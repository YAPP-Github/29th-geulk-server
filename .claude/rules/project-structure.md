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

테이블당 1개로 나눈다. 특별한 이유가 있을 때만 합친다. 인증 사진은 인증 없이 존재할 수 없어 `goalverification`에 함께 둔다. 로그인은 자기 테이블이 없고 refresh 토큰은 로그인 없이 존재할 수 없어 `auth`에 함께 둔다.

```
com.yapp.geulk
├─ member/               회원
├─ socialaccount/        소셜 계정
├─ termsagreement/       약관 동의
├─ room/                 방
├─ roommember/           방 멤버
├─ goal/                 목표
├─ goalcycle/            주기
├─ penaltybattle/        벌칙 배틀
├─ battlewinner/         벌칙 당첨
├─ goalverification/     인증, 인증 사진
├─ chatmessage/          채팅 메시지
├─ chatmessagereaction/  채팅 메시지 이모지 반응
├─ scratch/              긁기
├─ devicetoken/          기기 토큰
├─ notification/         알림
├─ notificationsetting/  알림 설정
├─ report/               신고
├─ block/                차단
├─ auth/                 로그인, 토큰 재발급, refresh 토큰
└─ global/               config, properties, error, response, auth, common, s3
```

- 패키지 이름은 소문자를 붙여 쓴다 (`roommember`). 대문자나 밑줄을 넣지 않는다
- 도메인 패키지 안은 `controller`, `service`, `repository`, `domain`, `dto`로 나눈다. `dto`는 다시 `request`, `response`, `internal`로 나눈다
- 아래 두 패키지는 넣을 클래스가 생길 때만 만든다
  - `infra`: 외부 시스템과 통신하는 코드 (`SocialTokenVerifier`)
  - `support`: 외부 통신과 DB 없이 입력만으로 동작하는 보조 코드 (`AccessTokenProvider`, `RefreshTokenProvider`)
- enum은 그 값을 쓰는 엔티티와 같은 패키지에 둔다
- `global`에는 여러 도메인이 함께 쓰는 코드만 둔다
- `@ConfigurationProperties` 클래스는 쓰는 도메인과 관계없이 `global/properties`에 모은다
