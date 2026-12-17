package com.example.blog.post;

import java.time.LocalDateTime;

/** 글 응답 DTO. 엔티티(Post)를 그대로 내보내지 않고 화면에 필요한 값만 담는다. */
public record PostResponse(Long id, String title, String content, String writer, LocalDateTime createdAt) {

    public static PostResponse from(Post post) {
        return new PostResponse(post.getId(), post.getTitle(), post.getContent(), post.getWriter(), post.getCreatedAt());
    }
}
