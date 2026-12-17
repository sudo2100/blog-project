package com.example.blog.comment;

import com.example.blog.post.Post;
import com.example.blog.post.PostRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

import static org.junit.jupiter.api.Assertions.*;

@Transactional
@SpringBootTest
class CommentServiceTests {
    @Autowired CommentService commentService;
    @Autowired CommentRepository commentRepository;
    @Autowired PostRepository postRepository;

    Post post;
    Long commentId;

    @BeforeEach
    void setUp(){
        post = postRepository.save(new Post("제목", "내용", "writer1"));
        commentId = commentService.create(post.getId(), "첫 댓글", "hong").id();
    }

    @Test
    void 작성자는_수정할_수_있다(){
        assertEquals("고친 댓글", commentService.update(commentId,
                "고친 댓글", "hong").content());
    }

    @Test
    void 다른_사용자는_수정할_수_없다(){
        assertThrows(AccessDeniedException.class, () -> commentService.update(commentId,
                "x", "lee"));
    }

    @Test
    void 관리자도_남의_댓글은_수정할_수_없다(){
        assertThrows(AccessDeniedException.class, () -> commentService.update(commentId,
                "x", "admin"));
    }

    @Test
    void 관리자는_남의_댓글을_삭제할_수_있다(){
        commentService.delete(commentId, "admin", true);
        assertFalse(commentRepository.existsById(commentId));
    }

    @Test
    void 다른_사용자는_삭제할_수_없다(){
        assertThrows(AccessDeniedException.class, () -> commentService.delete(commentId,
                "kim", false));
        assertTrue(commentRepository.existsById(commentId));
    }

    @Test
    void 작성자는_삭제할_수_있다(){
        commentService.delete(commentId, "hong", false);
        assertFalse(commentRepository.existsById(commentId));
    }

    @Test
    void 빈_댓글은_쓸_수_없다(){
        assertThrows(IllegalArgumentException.class, () -> commentService.create(post.getId(), "   ", "hong"));
    }

    @Test
    void 없는_글에는_댓글을_쓸_수_없다(){
        assertThrows(NoSuchElementException.class, () -> commentService.create(-1L, "댓글", "hong"));
    }
}
