package com.example.blog.comment;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CommentRepository extends JpaRepository<Comment, Long> {
    List<Comment> findByPostIdOrderByIdAsc(Long postId); //글 하나의 댓글(오래된 순)
    long deleteByPostId(Long postId);  //글 삭제 전에 그 글의 댓글 삭제
    long deleteByWriter(String writer);  // 회원 삭제 전에 그 회원의 댓글 삭제
    long deleteByPostWriter(String writer); // 회원 삭제 전에 그 회원 글에 달린 댓글 삭제
}
