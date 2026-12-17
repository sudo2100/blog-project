package com.example.blog.comment;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RequiredArgsConstructor
@RequestMapping("/api")
@RestController
public class CommentController {
    private final CommentService commentService;

    @GetMapping("/posts/{postId}/comments")
    public List<CommentResponse> list(@PathVariable Long postId){
        return commentService.findByPost(postId);
    }

    @PostMapping("/posts/{postId}/comments")
    @ResponseStatus(HttpStatus.CREATED)
    public CommentResponse create(@PathVariable Long postId,
          @RequestBody CommentRequest request, Authentication authentication){
        return commentService.create(postId, request.content(), authentication.getName());
    }

    @PutMapping("/comments/{id}")
    public CommentResponse update(@PathVariable Long id,
          @RequestBody CommentRequest request, Authentication authentication){
        return commentService.update(id, request.content(), authentication.getName());
    }

    @DeleteMapping("/comments/{id}")
    public Map<String, Long> delete(@PathVariable Long id,
            Authentication authentication){
        commentService.delete(id, authentication.getName(), isAdmin(authentication));
        return Map.of("id", id);
    }

    // 토큰에 담긴 권한(ROLE_ADMIN)으로 관리자인지 확인
    private static boolean isAdmin(Authentication authentication){
        return authentication.getAuthorities().stream()
                .anyMatch(a -> a.getAuthority().equals("ROLE_ADMIN"));
    }
}
