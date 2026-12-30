# 코드 리뷰 지침

긁? 앱의 API 서버다. Java 21, Spring Boot, Spring Data JPA, PostgreSQL, Flyway를 쓴다.

## 작성 방식

- 리뷰는 한국어로 쓴다. 코드와 식별자는 원문 그대로 둔다
- 코멘트 앞에 꼬리표를 붙인다: `[필수]` 반영해야 머지, `[제안]` 작성자가 결정, `[질문]` 의도 확인
- 코멘트 하나에는 지적 하나만 담고, 왜 문제인지와 어떻게 고칠지를 짧게 적는다
- 같은 지적이 여러 곳이면 한 번만 달고 나머지 위치를 함께 적는다

## 리뷰 기준

- 버그, 보안, 데이터 정합성, 동시성, 쿼리 성능 순으로 본다
- 아래 컨벤션을 어긴 코드를 지적한다. 어떤 규칙인지 함께 적는다
- 변경된 줄에서 근거를 댈 수 있는 문제만 지적한다. 확인을 부탁하거나 변경 내용을 설명하는 코멘트는 달지 않는다
- 포맷은 CI가 검사하므로 지적하지 않는다
- 라이브러리나 액션의 버전이 존재하지 않는다는 지적은 하지 않는다. 학습 시점 이후에 나온 버전일 수 있다

## 컨벤션

@.claude/rules/code-convention/common.md

@.claude/rules/code-convention/controller.md

@.claude/rules/code-convention/service.md

@.claude/rules/code-convention/repository.md

@.claude/rules/code-convention/domain.md

@.claude/rules/code-convention/dto.md

@.claude/rules/migration.md

@.claude/spec/test-convention.md
