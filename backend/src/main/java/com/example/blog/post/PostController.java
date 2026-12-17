package com.example.blog.post;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

/**
 * 글 API. 컨트롤러는 요청/응답만 다루고, 검사와 저장은 PostService 가 한다.
 * 예외 → JSON 변환은 common.GlobalExceptionHandler 가 맡는다.
 */
@RequestMapping("/api/posts")
@RequiredArgsConstructor
@RestController
public class PostController {

    private final PostService postService;

    /** 글 목록 (최신 글부터) */
    @GetMapping
    public List<PostResponse> list(){
        return postService.findAll();
    }

    @GetMapping("/{id}")
    public PostResponse get(@PathVariable Long id){
        return postService.findById(id);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public PostResponse create(@RequestBody PostRequest request, Authentication authentication){
        // 글쓴이는 클라이언트가 보내지 않고 로그인 아이디로 채운다 (위조 방지)
        return postService.create(request, authentication.getName());
    }

    @PutMapping("/{id}")
    public PostResponse update(@PathVariable Long id, @RequestBody PostRequest request, Authentication authentication){
        return postService.update(id, request, authentication);
    }

    /** 글 삭제: 작성자 본인 또는 ADMIN (아니면 403) */
    @DeleteMapping("/{id}")
    public Map<String, Long> delete(@PathVariable Long id, Authentication authentication){
        postService.delete(id, authentication);
        return Map.of("id", id);
    }
}
