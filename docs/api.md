# API 명세

모든 오류 응답은 `{ "error": "메시지" }` 형식 (GlobalExceptionHandler)
- 400 입력값 오류 · 401 로그인 필요 · 403 권한 없음 · 404 대상 없음

# 회원 / 인증

## POST /api/signup
회원가입 (누구나)
요청: { "username": "kim", "password": "pass1234" }
응답 201: { "id": 2 }
응답 400: 아이디·비밀번호 누락, 아이디 30자 초과, 비밀번호 4자 미만, 이미 사용 중인 아이디

## POST /api/auth/login
로그인 → 토큰 발급
요청: { "username": "kim", "password": "pass1234" }
응답 200: { "token": "eyJ...", "tokenType": "Bearer", "expiresIn": 3600, "user": { "id": 2, "username": "kim", "role": "USER", "createdAt": "..." } }
응답 401: 아이디 또는 비밀번호 오류

## GET /api/auth/me
현재 로그인 사용자 (`Authorization: Bearer {토큰}`)
응답 200: { "id": 2, "username": "kim", "role": "USER", "createdAt": "..." }
응답 401: 토큰 없음/만료, 또는 토큰은 유효하지만 삭제된 회원

> 회원 목록 `GET /api/users` 는 비로그인도 볼 수 있어서 삭제했다. 관리자용 `GET /api/admin/users` 를 쓴다.

# 글

## GET /api/posts
글 목록 (최신 글부터, 누구나)
응답 200: [ { "id": 2, "title": "제목", "content": "내용", "writer": "kim", "createdAt": "..." } ]

## GET /api/posts/{id}
글 1개 조회 (누구나)
응답 200: { "id": 1, "title": "첫 글", "content": "안녕하세요", "writer": "admin", "createdAt": "..." }
응답 404: { "error": "글을 찾을 수 없습니다." }

## POST /api/posts
글 작성 (로그인 필요, writer 는 토큰의 아이디로 채움)
요청: { "title": "제목", "content": "내용" }
응답 201: { "id": 2, "title": "제목", "content": "내용", "writer": "kim", "createdAt": "..." }
응답 400: 제목 없음, 제목 255자 초과, 내용 2000자 초과

## PUT /api/posts/{id}
글 수정 (작성자 본인만)
응답 200: 수정된 글 · 400: 제목 없음 · 403: 작성자 아님 · 404: 없는 글

## DELETE /api/posts/{id}
글 삭제 (작성자 본인 또는 ADMIN, 댓글도 함께 삭제)
응답 200: { "id": 2 } · 403 · 404

# 댓글

## GET /api/posts/{postId}/comments
댓글 목록 (오래된 순, 누구나) · 404: 없는 글

## POST /api/posts/{postId}/comments
댓글 작성 (로그인 필요). 요청: { "content": "댓글" } · 201 · 400: 빈 댓글/500자 초과 · 404

## PUT /api/comments/{id}
댓글 수정 (작성자만) · 200 · 403 · 404

## DELETE /api/comments/{id}
댓글 삭제 (작성자 또는 ADMIN) · 200: { "id": 3 } · 403 · 404

# 관리자 API (/api/admin/**)
모든 요청에 `Authorization: Bearer {토큰}` 필요. ROLE_ADMIN 만 접근 가능 (비로그인 401, USER 403).
기본 관리자 계정: 시작 시 `admin` / `admin1234` 가 없으면 생성 (ADMIN_USERNAME, ADMIN_PASSWORD 환경변수로 변경).

## GET /api/admin/dashboard
현황: 회원 수, 글 수, 최근 글 5개, 회원 목록(최신 가입순)
응답 200: { "userCount": 2, "postCount": 3, "recentPosts": [ { "id": 3, "title": "제목", "writer": "kim", "createdAt": "..." } ], "users": [ { "id": 2, "username": "kim", "role": "USER", "createdAt": "..." } ] }

## GET /api/admin/users
회원 목록 (최신 가입순, 비밀번호 제외)
응답 200: [ { "id": 2, "username": "kim", "role": "USER", "createdAt": "..." } ]

## PATCH /api/admin/users/{id}/role
회원 권한 변경. 바뀐 권한은 그 회원이 다시 로그인해 새 토큰을 받으면 적용된다.
요청: { "role": "ADMIN" }   (USER 또는 ADMIN)
응답 200: { "id": 2, "username": "kim", "role": "ADMIN", "createdAt": "..." }
응답 400: 잘못된 권한 값, 자기 자신의 권한 변경
응답 404: 없는 회원

## DELETE /api/admin/users/{id}
회원 삭제. 그 회원이 쓴 글도 같은 트랜잭션에서 함께 삭제
응답 200: { "id": 2, "deletedPosts": 1 }
응답 400: 자기 자신 삭제
응답 404: 없는 회원

## GET /api/admin/posts
전체 글 목록 (최신순, 본문 제외)
응답 200: [ { "id": 3, "title": "제목", "writer": "kim", "createdAt": "..." } ]

## DELETE /api/admin/posts/{id}
글 삭제 (작성자와 관계없이)
응답 200: { "id": 3 }
응답 404: 없는 글
