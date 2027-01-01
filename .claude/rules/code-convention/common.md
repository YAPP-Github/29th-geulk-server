---
description: 모든 Java 소스에 적용되는 공통 규칙. 레이어, 객체 설계, Lombok, 에러 처리, 시간, 코드 모양
paths:
  - "src/**/*.java"
---

# 공통 코드 컨벤션

## 설계

- 의존 방향은 Controller → Service → Repository다. 역방향으로 참조하지 않는다
- Service는 `infra`와 `support`를 쓸 수 있고, 반대 방향으로는 참조하지 않는다
- 비즈니스 규칙은 도메인 객체나 정책 클래스에 둔다. Service는 조립만 한다. `support`에는 비즈니스 규칙을 두지 않는다
- 메서드 이름은 동사로 시작한다 (`createRoom`, `closeRoom`)
- DTO는 record로 만든다
- 주입 필드는 Service, Repository, 그 밖의 것(`KoreanTime` 등) 순서로 둔다

## 이름

- 변수 이름만 보고 무엇인지 알 수 있게 짓는다. 비슷한 값이 함께 쓰이면 종류까지 적는다 (`savedToken` 대신 `savedRefreshToken`, `token` 대신 `accessToken`)
- 같은 동작은 같은 동사로 부른다. 하나는 `create`, 다른 하나는 `generate`로 섞어 쓰지 않는다 (`createAccessToken`, `createRefreshToken`)

## Lombok

- `@Getter`, `@RequiredArgsConstructor`, `@NoArgsConstructor(access = PROTECTED)`만 쓴다. DTO에는 `@Builder(access = PRIVATE)`도 쓴다
- `@Setter`, `@Data`를 비롯한 나머지는 쓰지 않는다. 로거는 `LoggerFactory.getLogger`로 직접 선언한다

## 에러 처리

- 에러는 `ErrorCode`에 정의하고 `RestApiException`으로 던진다
- 에러 코드 이름은 도메인 이름으로 시작한다 (`ROOM_NOT_FOUND`). 도메인에 속하지 않는 에러는 `COMMON_`으로 시작한다
- 응답 변환은 `global/error`의 `@RestControllerAdvice` 한 곳에서만 한다. Controller나 Service에서 예외를 응답으로 바꾸지 않는다
- 클라이언트가 `message`를 사용자에게 그대로 보여 준다. 예외 원문, SQL, 내부 식별자를 넣지 않는다
- 4xx 로그에는 예외 종류와 필드 이름만 남긴다. 사용자가 입력한 값은 남기지 않는다

```java
ROOM_NOT_FOUND(NOT_FOUND, "방을 찾을 수 없습니다."),

throw new RestApiException(ROOM_NOT_FOUND);
```

## 날짜와 시각

- 시각은 `LocalDateTime`, 날짜(인증일, 주기 시작일과 종료일)는 `LocalDate`로 다룬다. 둘 다 한국 시간이다
- 현재 시각과 오늘 날짜는 `KoreanTime`을 주입받아 `now()`, `today()`로 구한다. `LocalDateTime.now()`와 `LocalDate.now()`는 서버 시간대를 따르므로 직접 쓰지 않는다

## 설정

- 공통값은 `application.yml`, 환경별 값은 `application-{local|dev|prod}.yml`에 둔다
- 비밀값은 환경 변수로 받는다

## 주석

- 메인 코드에는 주석을 달지 않는다. 설명이 필요하면 이름과 구조로 드러내고, 정책 배경은 `.claude/spec/service-policy/`에 적는다
- 예외: `ErrorCode`의 도메인 구분 라벨(`// Room`), 코드만으로 알 수 없고 모르면 버그로 이어지는 제약
- 테스트 코드에는 필요하면 달아도 된다

## 코드 모양

포맷터를 쓰지 않으므로 직접 지킨다. 도구가 맞춰 주는 것은 안 쓰는 import 제거뿐이다. 기존 코드는 그 부분을 고칠 때 맞추고, 모양만 바꾸는 수정은 하지 않는다.

### 줄바꿈

- 들여쓰기는 4칸, 이어지는 줄은 8칸이다
- 한 줄 길이는 숫자로 제한하지 않는다. 한눈에 읽히면 한 줄에 쓰고, 안 읽히면 나눈다
- `=`과 `return` 바로 뒤에서 줄을 바꾸지 않는다
- 메서드, 생성자, record 선언의 파라미터가 2개 이상이면 줄마다 하나씩 쓰고 닫는 괄호는 단독 줄에 둔다. 1개면 한 줄에 쓴다. 람다 파라미터는 대상이 아니고, DTO record는 `dto.md`를 따른다
- 호출을 여러 줄로 나누면 인자도 줄마다 하나씩 쓰고 닫는 괄호는 단독 줄에 둔다. `Map.of`의 키와 값처럼 짝인 인자는 한 줄에 둔다
- 중첩된 호출은 `save(RefreshToken.create(`처럼 붙이지 않고 단계마다 나눈다. 너무 깊어지면 안쪽 값을 지역 변수로 뺀다
- 메서드 체인은 첫 호출을 대상과 같은 줄에 두고 다음 호출부터 나눈다. `builder()`나 `new`로 시작하면 그 뒤부터 나눈다. 짝인 호출(`.anyRequest().authenticated()`)은 한 줄에 둔다

```java
public static RefreshToken create(
        Member member,
        String tokenHash,
        LocalDateTime expiresAt
) {}

Member member = socialAccountService.findMember(provider, providerUserId)
        .orElseGet(() -> registerMember(provider, providerUserId));

refreshTokenRepository.save(
        RefreshToken.create(
                member,
                refreshTokenProvider.hashRefreshToken(refreshToken),
                koreanTime.now().plus(jwtProperties.refreshTokenTtl())
        )
);
```

### 어노테이션과 import

- 필드의 어노테이션은 필드와 다른 줄에 둔다. 메서드 파라미터의 어노테이션은 같은 줄에 둔다 (`@Valid @RequestBody LoginRequest request`). DTO record의 필드는 `dto.md`를 따른다
- enum 값과 상수는 static import로 쓴다 (`RestApiException(ROOM_NOT_FOUND)`, `@Enumerated(STRING)`). 한 파일에서 이름이 겹치면 클래스 이름을 붙인다
- 메서드는 static import로 쓰지 않는다 (`Map.of`, `Duration.ofSeconds`). 테스트의 검증, 스텁 메서드(`assertThat`, `given`)는 예외다
- static import는 일반 import 아래에 한 줄 띄우고 둔다. 와일드카드(`*`)를 쓰지 않는다

### 빈 줄

- 메서드 본문에서 논리 단계나 다루는 도메인이 바뀌면 빈 줄로 나눈다
- 주입 필드는 종류(Service, Repository, 그 밖의 것)가 바뀌는 곳에만 빈 줄을 넣는다
