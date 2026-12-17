package com.example.blog.admin;

import com.example.blog.comment.CommentRepository;
import com.example.blog.post.PostRepository;
import com.example.blog.user.User;
import com.example.blog.user.UserRepository;
import com.example.blog.user.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;
import java.util.Set;

/**
 * 관리자 기능: 현황 조회, 회원 권한 변경/삭제, 글 삭제.
 * 관리자 자신을 삭제하거나 자신의 권한을 바꾸는 것은 막는다 (관리자가 0명이 되는 사고 방지).
 */
@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class AdminService {
    private static final Set<String> ROLES = Set.of("USER", "ADMIN");

    private final UserRepository userRepository;
    private final PostRepository postRepository;
    private final CommentRepository commentRepository;

    public AdminDashboardResponse dashboard() {
        return new AdminDashboardResponse(
                userRepository.count(),
                postRepository.count(),
                postRepository.findTop5ByOrderByIdDesc().stream().map(AdminPostResponse::from).toList(),
                findUsers());
    }

    public List<UserResponse> findUsers() {
        return userRepository.findAllByOrderByIdDesc().stream().map(UserResponse::from).toList();
    }

    public List<AdminPostResponse> findPosts() {
        return postRepository.findAllByOrderByIdDesc().stream().map(AdminPostResponse::from).toList();
    }

    @Transactional
    public UserResponse changeRole(Long userId, String role, String loginUsername) {
        String newRole = role == null ? "" : role.trim().toUpperCase();
        if (!ROLES.contains(newRole)) {
            throw new IllegalArgumentException("권한은 USER 또는 ADMIN 만 가능합니다.");
        }
        User user = getUser(userId);
        if (user.getUsername().equals(loginUsername)) {
            throw new IllegalArgumentException("자신의 권한은 변경할 수 없습니다.");
        }
        user.changeRole(newRole);
        return UserResponse.from(user);
    }

    /** 회원과 그 회원이 쓴 글을 같은 트랜잭션에서 삭제. 삭제된 글 수를 돌려준다. */
    @Transactional
    public long deleteUser(Long userId, String loginUsername) {
        User user = getUser(userId);
        if (user.getUsername().equals(loginUsername)) {
            throw new IllegalArgumentException("자기 자신은 삭제할 수 없습니다.");
        }
        commentRepository.deleteByWriter(user.getUsername());   // 이 회원이 쓴 댓글
        commentRepository.deleteByPostWriter(user.getUsername());  // 이 회원 글에 달린 댓글
        long deletedPosts = postRepository.deleteByWriter(user.getUsername());
        userRepository.delete(user);
        return deletedPosts;
    }

    @Transactional
    public void deletePost(Long postId) {
        if (!postRepository.existsById(postId)) {
            throw new NoSuchElementException("글을 찾을 수 없습니다.");
        }
        commentRepository.deleteByPostId(postId);  //댓글 먼저(외래 키)
        postRepository.deleteById(postId);
    }

    private User getUser(Long userId) {
        return userRepository.findById(userId)
                .orElseThrow(() -> new NoSuchElementException("회원을 찾을 수 없습니다."));
    }
}
