# 파일 업로드, 조회

사진, 손그림, 음성은 비공개 S3에 둔다. 파일은 서버를 거치지 않고 앱이 S3와 직접 주고받는다. 서버는 URL을 발급하고 DB에 key(S3 안의 파일 경로)를 저장한다.

도메인 코드는 `S3Storage`만 쓴다. AWS SDK를 직접 부르지 않는다.

## 흐름

1. 앱이 파일 형식과 용량을 보내고 업로드 URL을 요청한다
2. 서버가 `createUploadUrl`로 `key`, `url`, `headers`, `expiresAt`을 준다
3. 앱이 `url`에 `headers`를 그대로 넣어 `PUT`으로 올린다. 10분 안에 올려야 한다
4. 앱이 `key`를 담아 메시지나 인증 등록을 요청한다
5. 서버가 `validateUploaded`로 확인한 뒤 `key`를 저장한다
6. 조회할 때 서버가 `createDownloadUrl`로 만든 URL을 응답에 담는다. 1시간 동안 쓸 수 있다

## 사용법

```java
S3UploadUrl uploadUrl = s3Storage.createUploadUrl(S3FileCategory.CHAT_PHOTO, memberId, contentType, contentLength);

s3Storage.validateUploaded(S3FileCategory.CHAT_PHOTO, memberId, request.imageKey());

String imageUrl = s3Storage.createDownloadUrl(chatMessage.getImageKey());

s3Storage.deleteFile(chatMessage.getImageKey());
```

- `memberId`는 로그인한 회원의 ID를 넣는다. 요청 본문에서 받지 않는다
- 앱이 보낸 key는 저장하기 전에 반드시 `validateUploaded`를 거친다. 다른 회원의 파일과 올리지 않은 파일을 막는다
- `createDownloadUrl`과 `deleteFile`은 권한을 확인하지 않는다. 방 멤버인지, 차단 관계인지, 본인 것인지는 부르기 전에 검증한다
- `deleteFile`은 되돌릴 수 없다. DB 트랜잭션이 커밋된 뒤에 부른다
- DB에는 URL이 아니라 key를 저장한다. URL은 만료된다

## 용도별 제한

| `S3FileCategory` | 형식 (`Content-Type`) | 최대 용량 |
|---|---|---|
| `VERIFICATION_PHOTO` | `image/jpeg`, `image/png` | 10MB |
| `CHAT_PHOTO` | `image/jpeg`, `image/png` | 10MB (임시) |
| `DRAWING` | `image/png` | 5MB (임시) |
| `VOICE` | `audio/mp4` (M4A) | 5MB (임시) |

제한을 바꾸거나 용도를 추가할 때는 `S3FileCategory`만 고친다.

## 앱 개발자가 알아야 할 것

- HEIC는 받지 않는다. JPEG로 바꿔 올린다
- 업로드할 때의 `Content-Type`, `Content-Length`가 URL을 요청할 때 보낸 값과 다르면 S3가 403으로 거절한다
- 서버와 S3는 파일 내용이 실제로 그 형식인지 검사하지 않는다. 앱이 파일에 맞는 `Content-Type`을 보내야 한다
- 조회 URL은 받을 때마다 달라진다. 이미지 캐시는 URL이 아니라 `?` 앞의 경로를 기준으로 잡는다

## 로컬, 테스트

- `./gradlew bootTestRun`은 가짜 S3(S3Mock)를 함께 띄운다. AWS 계정이 없어도 된다
- 파일을 다루는 통합 테스트는 `@Import`에 `S3MockConfiguration.class`를 추가한다
- S3Mock은 서명과 만료를 검사하지 않는다. 형식이나 용량이 다른 업로드의 거절은 dev에서 확인한다
