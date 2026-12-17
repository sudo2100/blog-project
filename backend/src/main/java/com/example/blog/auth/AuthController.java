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

    /**
     * 현재 로그인 사용자. 토큰은 유효하지만 그사이 관리자가 회원을 삭제했다면 401 을 돌려준다.
     * (예전에는 orElseThrow() 로 500 이 났다. 401 이면 프론트가 저장된 토큰을 지운다)
     */
    @GetMapping("/me")
    public ResponseEntity<?> me(Authentication authentication) {
        return userRepository.findByUsername(authentication.getName())
                .<ResponseEntity<?>>map(user -> ResponseEntity.ok(UserResponse.from(user)))
                .orElseGet(() -> ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                        .body(Map.of("error", "회원 정보가 없습니다. 다시 로그인하세요.")));
    }

    private UserResponse findUser(String username) {
        return userRepository.findByUsername(username)
                .map(UserResponse::from)
                .orElseThrow(() -> new java.util.NoSuchElementException("회원을 찾을 수 없습니다."));
    }
}
