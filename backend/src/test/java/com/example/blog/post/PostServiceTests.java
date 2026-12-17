package com.example.blog.post;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class PostServiceTests {

    @Autowired PostService postService;
    @Autowired PostRepository postRepository;

    Post post;

    @BeforeEach
    void setUp() {
        post = postRepository.save(new Post("제목", "내용", "writer1"));
    }

    private Authentication auth(String username, String role) {
        return new UsernamePasswordAuthenticationToken(username, null,
                List.of(new SimpleGrantedAuthority("ROLE_" + role)));
    }

    @Test
    void 작성자는_수정할_수_있다() {
        PostResponse updated = postService.update(post.getId(), new PostRequest("새 제목", "새 내용"), auth("writer1", "USER"));
        assertEquals("새 제목", updated.title());
        assertEquals("새 내용", updated.content());
    }

    @Test
    void 다른_사용자는_수정할_수_없다() {
        assertThrows(AccessDeniedException.class,
                () -> postService.update(post.getId(), new PostRequest("x", "y"), auth("other", "USER")));
    }

    @Test
    void 관리자도_남의_글은_수정할_수_없다() {
        assertThrows(AccessDeniedException.class,
                () -> postService.update(post.getId(), new PostRequest("x", "y"), auth("admin", "ADMIN")));
    }

    @Test
    void 작성자는_삭제할_수_있다() {
        postService.delete(post.getId(), auth("writer1", "USER"));
        assertFalse(postRepository.existsById(post.getId()));
    }

    @Test
    void 제목이_비면_수정할_수_없다() {
        assertThrows(IllegalArgumentException.class,
                () -> postService.update(post.getId(), new PostRequest(" ", "y"), auth("writer1", "USER")));
    }

    @Test
    void 관리자는_남의_글을_삭제할_수_있다() {
        postService.delete(post.getId(), auth("admin", "ADMIN"));
        assertFalse(postRepository.existsById(post.getId()));
    }

    @Test
    void 다른_사용자는_삭제할_수_없다() {
        assertThrows(AccessDeniedException.class,
                () -> postService.delete(post.getId(), auth("other", "USER")));
        assertTrue(postRepository.existsById(post.getId()));
    }

    @Test
    void 없는_글은_404() {
        assertThrows(NoSuchElementException.class,
                () -> postService.delete(-1L, auth("writer1", "USER")));
    }

    @Test
    void 글쓴이는_로그인_아이디로_저장된다() {
        PostResponse saved = postService.create(new PostRequest("  새 글  ", "내용"), "kim");
        assertEquals("새 글", saved.title());     // 앞뒤 공백 제거
        assertEquals("kim", saved.writer());
    }

    @Test
    void 제목이_없으면_등록할_수_없다() {
        assertThrows(IllegalArgumentException.class,
                () -> postService.create(new PostRequest(null, "내용"), "kim"));
        assertThrows(IllegalArgumentException.class,
                () -> postService.create(new PostRequest("   ", "내용"), "kim"));
    }

    @Test
    void 목록은_최신_글부터() {
        PostResponse newer = postService.create(new PostRequest("나중 글", "내용"), "kim");
        assertEquals(newer.id(), postService.findAll().get(0).id());
    }
}
