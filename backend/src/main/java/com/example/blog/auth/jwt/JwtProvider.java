package com.example.blog.auth.jwt;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.io.Decoders;
import io.jsonwebtoken.security.Keys;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.GrantedAuthority;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

/**
 * JWT 발급과 검증을 담당한다.
 * - 발급: 로그인 성공 시 아이디(sub)와 권한(roles)을 담아 서명
 * - 검증: 요청의 토큰 서명/만료를 확인하고 Authentication 으로 되돌림
 */
@Component
public class JwtProvider {
    private static final String ROLES_CLAIM = "roles";

    private final SecretKey key;
    private final long expirationMs;

    public JwtProvider(@Value("${jwt.secret}") String secret,
                       @Value("${jwt.expiration-ms}") long expirationMs) {
        this.key = Keys.hmacShaKeyFor(Decoders.BASE64.decode(secret));
        this.expirationMs = expirationMs;
    }

    public String createToken(Authentication authentication) {
        String roles = authentication.getAuthorities().stream()
                .map(GrantedAuthority::getAuthority)
                .collect(Collectors.joining(","));
        Date now = new Date();
        return Jwts.builder()
                .subject(authentication.getName())
                .claim(ROLES_CLAIM, roles)
                .issuedAt(now)
                .expiration(new Date(now.getTime() + expirationMs))
                .signWith(key)
                .compact();
    }

    public long getExpirationMs() {
        return expirationMs;
    }

    /** 유효한 토큰이면 Authentication, 서명이 틀렸거나 만료됐으면 null */
    public Authentication getAuthentication(String token) {
        try {
            Claims claims = Jwts.parser().verifyWith(key).build()
                    .parseSignedClaims(token)
                    .getPayload();
            String roles = claims.get(ROLES_CLAIM, String.class);
            List<SimpleGrantedAuthority> authorities = roles == null || roles.isBlank()
                    ? List.of()
                    : java.util.Arrays.stream(roles.split(",")).map(SimpleGrantedAuthority::new).toList();
            return UsernamePasswordAuthenticationToken.authenticated(claims.getSubject(), null, authorities);
        } catch (JwtException | IllegalArgumentException e) {
            return null;
        }
    }
}
