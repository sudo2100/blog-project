package com.example.blog.auth;

import com.example.blog.auth.jwt.JwtProvider;
import com.example.blog.user.UserRepository;
import com.example.blog.user.UserResponse;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.bind.annotation.*;

import java.util.Map;

/**
 * 로그인(토큰 발급) / 현재 사용자 조회 API.
 * JWT 는 서버에 상태를 저장하지 않으므로 로그아웃은 클라이언트가 토큰을 버리는 것으로 처리한다.
 */
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@RestController
public class AuthController {
    private final AuthenticationManager authenticationManager;
    private final JwtProvider jwtProvider;
    private final UserRepository userRepository;

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request) {
        Authentication authentication;
        try {
            authentication = authenticationManager.authenticate(
                    UsernamePasswordAuthenticationToken.unauthenticated(request.username(), request.password()));
        } catch (AuthenticationException e) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(Map.of("error", "아이디 또는 비밀번호가 올바르지 않습니다."));
        }

        String token = jwtProvider.createToken(authentication);
        return ResponseEntity.ok(new LoginResponse(
                token, "Bearer", jwtProvider.getExpirationMs() / 1000, findUser(authentication.getName())));
    }

    @GetMapping("/me")
    public UserResponse me(Authentication authentication) {
        return findUser(authentication.getName());
    }

    private UserResponse findUser(String username) {
        return userRepository.findByUsername(username)
                .map(UserResponse::from)
                .orElseThrow();
    }
}
