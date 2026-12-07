# API 명세

## GET /api/posts
글 목록
응답 200: [ { "id": 1, "title": "첫 글", "content": "안녕하세요" } ]

## GET /api/posts/{id}
글 1개 조회
응답 200: { "id": 1, "title": "첫 글", "content": "안녕하세요" }
응답 404: 없는 글

## POST /api/posts
글 작성
요청: { "title": "제목", "content": "내용" }
응답 201: { "id": 2, "title": "제목", "content": "내용" }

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
