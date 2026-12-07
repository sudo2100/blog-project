package com.example.blog.admin;

import com.example.blog.user.UserResponse;

import java.util.List;

/** 관리자 대시보드: 회원 수, 글 수, 최근 글 5개, 회원 목록(최신 가입순) */
public record AdminDashboardResponse(long userCount, long postCount,
                                     List<AdminPostResponse> recentPosts, List<UserResponse> users) {
}
