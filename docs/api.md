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