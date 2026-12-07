package com.example.blog.post;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface PostRepository extends JpaRepository<Post, Long> {
    List<Post> findAllByOrderByIdDesc();
    List<Post> findTop5ByOrderByIdDesc();
    long deleteByWriter(String writer);
}
