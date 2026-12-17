-- 샘플 글 (application.yaml 의 spring.sql.init.mode 가 never 라서 지금은 실행되지 않음, 7단원 참고)
-- writer 는 users.username 과 맞춰야 수정/삭제 버튼이 보인다
INSERT INTO post (title, content, writer) VALUES ('첫 글', '안녕하세요. 팀 블로그입니다.', 'admin');
INSERT INTO post (title, content, writer) VALUES ('두 번째 글', 'React와 Spring Boot로 만들었습니다.', 'admin');
