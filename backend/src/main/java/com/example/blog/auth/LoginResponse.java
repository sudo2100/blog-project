package com.example.blog.auth;

import com.example.blog.user.UserResponse;

/** 로그인 성공 응답: 액세스 토큰 + 사용자 정보 */
public record LoginResponse(String token, String tokenType, long expiresIn, UserResponse user) {
}
