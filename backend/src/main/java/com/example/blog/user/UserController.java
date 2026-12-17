package com.example.blog.user;

import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 회원가입 API.
 * 회원 목록은 관리자만 보도록 /api/admin/users 로 옮겼다. (예전 GET /api/users 는 비로그인도 볼 수 있었음)
 * 입력값 오류(IllegalArgumentException)는 GlobalExceptionHandler 가 400 으로 바꾼다.
 */
@RequestMapping("/api")
@RequiredArgsConstructor
@RestController
public class UserController {
    private final UserService userService;

    @PostMapping("/signup")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Long> signup(@RequestBody AddUserRequest request){
        return Map.of("id", userService.save(request));
    }
}
