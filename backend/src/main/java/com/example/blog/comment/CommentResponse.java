package com.example.blog.comment;

import java.time.LocalDateTime;

public record CommentResponse(Long id, Long postId, String content, String writer,
                              LocalDateTime createdAt, LocalDateTime updatedAt) {

    public static CommentResponse from(Comment comment){
        return new CommentResponse(comment.getId(), comment.getPost().getId(),
                comment.getContent(), comment.getWriter(), comment.getCreatedAt(), comment.getUpdatedAt());
    }
}
