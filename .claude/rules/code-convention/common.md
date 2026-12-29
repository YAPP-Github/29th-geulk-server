---
description: 모든 Java 소스에 적용되는 공통 규칙. 레이어, 객체 설계, Lombok, 에러 처리, 시간, 포맷
paths:
  - "src/**/*.java"
---

# 공통 코드 컨벤션

## 설계

- 의존 방향은 Controller → Service → Repository다. 역방향으로 참조하지 않는다
- 비즈니스 규칙은 도메인 객체나 정책 클래스에 둔다. Service는 조립만 한다
- 메서드 이름은 동사로 시작한다 (`createRoom`, `closeRoom`)
- DTO는 record로 만든다

## Lombok

- `@Getter`, `@RequiredArgsConstructor`, `@NoArgsConstructor(access = PROTECTED)`만 쓴다
- `@Setter`, `@Data`를 비롯한 나머지는 쓰지 않는다. 로거는 `LoggerFactory.getLogger`로 직접 선언한다

## 에러 처리

- 에러는 `ErrorCode`에 정의하고 `RestApiException`으로 던진다
- 에러 코드 이름은 도메인 이름으로 시작한다 (`ROOM_NOT_FOUND`). 도메인에 속하지 않는 에러는 `COMMON_`으로 시작한다
- 응답 변환은 `global/error`의 `@RestControllerAdvice` 한 곳에서만 한다. Controller나 Service에서 예외를 응답으로 바꾸지 않는다
- 클라이언트가 `message`를 사용자에게 그대로 보여 준다. 예외 원문, SQL, 내부 식별자를 넣지 않는다
- 4xx 로그에는 예외 종류와 필드 이름만 남긴다. 사용자가 입력한 값은 남기지 않는다

```java
ROOM_NOT_FOUND(HttpStatus.NOT_FOUND, "방을 찾을 수 없습니다."),

throw new RestApiException(ErrorCode.ROOM_NOT_FOUND);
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

## 포맷팅

- 들여쓰기는 4칸, 줄바꿈 연속은 8칸이다
- 포맷은 Spotless(google-java-format AOSP 스타일)가 강제한다. 손으로 맞추지 말고 `./gradlew spotlessApply`를 쓴다
- 커밋할 때 pre-commit 훅이 스테이징된 Java 파일을 자동으로 포맷한다
- 메서드, 생성자, record 선언의 파라미터가 2개 이상이면 줄마다 하나씩 쓰고 닫는 괄호는 단독 줄에 둔다. 1개면 한 줄에 쓴다
- 호출부는 인자가 한 줄에 들어가면 그대로 쓴다. 여는 괄호 바로 뒤에서 줄이 바뀌면 닫는 괄호를 단독 줄에 둔다
- 람다 파라미터는 이 규칙의 대상이 아니다
- 필드의 어노테이션은 필드와 다른 줄에 둔다
- static import는 일반 import 아래에 두고, 와일드카드(`*`)를 쓰지 않는다
- 이 규칙들도 `spotlessApply`가 맞춘다 (`gradle/java-line-breaks.gradle`). 파라미터 사이에 주석이 있는 선언은 건너뛴다

```java
public Room findRoom(Long roomId) {}

public void joinRoom(
        Long roomId,
        Long memberId
) {}

logger.warn(
        "%s %s"
                .formatted(
                        errorCode,
                        invalidFields
                )
);
```

## 빈 줄

포맷터가 맞춰 주지 않으므로 직접 지킨다.

- 메서드 본문에서 논리 단계나 다루는 도메인이 바뀌면 빈 줄로 나눈다
- 주입 필드는 Service, Repository, 그 밖의 것(`KoreanTime` 등) 순서로 묶고, 종류가 바뀌는 곳에만 빈 줄을 넣는다
