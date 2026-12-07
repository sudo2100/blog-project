package com.example.blog.admin;

/** 권한 변경 요청: { "role": "ADMIN" } 또는 { "role": "USER" } */
public record RoleUpdateRequest(String role) {
}
