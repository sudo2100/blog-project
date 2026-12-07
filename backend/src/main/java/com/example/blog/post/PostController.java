package com.example.blog.post;

import org.springframework.http.HttpStatus;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;

@RequestMapping("/api/posts")
@RestController
public class PostController {

    private final PostRepository postRepository;

    public PostController(PostRepository postRepository){
        this.postRepository = postRepository;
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
}
