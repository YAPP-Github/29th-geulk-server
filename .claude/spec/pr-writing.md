---
description: PR 제목과 본문 작성 규칙 (템플릿만 채움). pr-writer 에이전트가 읽는다
---

# PR 작성 규칙

- 제목: `{type}: {설명}(#{이슈번호})`. 설명은 40자 이내 명사형
- 본문: `.github/PULL_REQUEST_TEMPLATE.md`의 각 섹션을 채운다. 템플릿의 HTML 주석은 넣지 않고, 섹션 사이의 `<br>`은 남긴다
- 템플릿에 없는 섹션을 추가하지 않는다
- `## Related Issue`에 `- close #{이슈번호}`를 쓴다
- `## Tasks`에는 무엇을, 왜 바꿨는지 쓴다
- `## Tasks`와 `## Review Points`의 항목 사이에는 빈 줄을 하나씩 넣는다. 소제목과 첫 항목 사이도 같다
- `## Review Points`에는 리뷰어가 특히 봐야 할 곳과 이유를 쓴다
