package com.example.blog.admin;

import com.example.blog.post.Post;

import java.time.LocalDateTime;

/** 관리자 화면용 글 요약 (본문 제외) */
public record AdminPostResponse(Long id, String title, String writer, LocalDateTime createdAt) {

    public static AdminPostResponse from(Post post) {
        return new AdminPostResponse(post.getId(), post.getTitle(), post.getWriter(), post.getCreatedAt());
    }
}
