package com.example.blog.post;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

@RequestMapping("/api/posts")
@RestController
public class PostController {

    private final PostRepository postRepository;
    private final PostService postService;

    public PostController(PostRepository postRepository, PostService postService){
        this.postRepository = postRepository;
        this.postService = postService;
    }

    @GetMapping
    public List<Post> list(){
        return postRepository.findAll();
    }

    @GetMapping("/{id}")
    public Post get(@PathVariable Long id){
        return postRepository.findById(id)
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND));
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Post create(@RequestBody PostRequest request, Authentication authentication){
        // 글쓴이는 클라이언트가 보내지 않고 로그인 아이디로 채운다 (위조 방지)
        return postRepository.save(new Post(request.title(), request.content(), authentication.getName()));
    }

    /** 글 수정: 작성자 본인 또는 ADMIN (아니면 403) */
    @PutMapping("/{id}")
    public Post update(@PathVariable Long id, @RequestBody PostRequest request, Authentication authentication){
        return postService.update(id, request, authentication);
    }

    /** 글 삭제: 작성자 본인 또는 ADMIN (아니면 403) */
    @DeleteMapping("/{id}")
    public Map<String, Long> delete(@PathVariable Long id, Authentication authentication){
        postService.delete(id, authentication);
        return Map.of("id", id);
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<Map<String, String>> badRequest(IllegalArgumentException e) {
        return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(NoSuchElementException.class)
    public ResponseEntity<Map<String, String>> notFound(NoSuchElementException e) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", e.getMessage()));
    }

    @ExceptionHandler(AccessDeniedException.class)
    public ResponseEntity<Map<String, String>> forbidden(AccessDeniedException e) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(Map.of("error", e.getMessage()));
    }
}
