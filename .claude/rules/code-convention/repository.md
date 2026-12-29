---
description: Repository 레이어 규칙. 조회 방식과 N+1 대응
paths:
  - "src/main/java/**/repository/**/*.java"
---

# Repository 컨벤션

- Spring Data JPA 인터페이스로 만든다
- 목록 조회는 N+1이 생기는지 확인한다. 생기면 fetch join이나 batch size로 해결한다
- 커서 목록은 `id < cursor` 조건에 id 내림차순으로 `size + 1`개를 조회하고, 결과를 `CursorResponse.of`에 넘긴다
- QueryDSL은 아직 도입하지 않았다. 동적 쿼리가 필요해지면 임의로 의존성을 넣지 말고 먼저 도입 여부를 확인받는다
