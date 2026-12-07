package com.example.blog.admin;

import com.example.blog.user.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.NoSuchElementException;

/**
 * 관리자 API. /api/admin/** 는 SecurityConfig 에서 hasRole("ADMIN") 으로 보호된다.
 * (비로그인 401, USER 403)
 */
@RequestMapping("/api/admin")
@RequiredArgsConstructor
@RestController
public class AdminController {
    private final AdminService adminService;

    @GetMapping("/dashboard")
    public AdminDashboardResponse dashboard() {
        return adminService.dashboard();
    }

    @GetMapping("/users")
    public List<UserResponse> users() {
        return adminService.findUsers();
    }

    @PatchMapping("/users/{id}/role")
    public UserResponse changeRole(@PathVariable Long id, @RequestBody RoleUpdateRequest request,
                                   Authentication authentication) {
        return adminService.changeRole(id, request.role(), authentication.getName());
    }

    @DeleteMapping("/users/{id}")
    public Map<String, Long> deleteUser(@PathVariable Long id, Authentication authentication) {
        long deletedPosts = adminService.deleteUser(id, authentication.getName());
        return Map.of("id", id, "deletedPosts", deletedPosts);
    }

    @GetMapping("/posts")
    public List<AdminPostResponse> posts() {
        return adminService.findPosts();
    }

    @DeleteMapping("/posts/{id}")
    public Map<String, Long> deletePost(@PathVariable Long id) {
        adminService.deletePost(id);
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
}
