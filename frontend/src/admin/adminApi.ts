import api from "../api/api";
import type { User } from "../auth/authApi";

export type Role = "USER" | "ADMIN";

export interface AdminPost {
  id: number;
  title: string;
  writer: string | null;
  createdAt: string | null;
}

export interface AdminDashboard {
  userCount: number;
  postCount: number;
  recentPosts: AdminPost[];
  users: User[];
}

// 관리자 API 호출은 이 파일에만 모아 둔다. (서버에서 ADMIN 만 허용)
export const adminApi = {
  dashboard: () => api.get<AdminDashboard>("/admin/dashboard").then(res => res.data),
  users: () => api.get<User[]>("/admin/users").then(res => res.data),
  changeRole: (id: number, role: Role) =>
    api.patch<User>(`/admin/users/${id}/role`, { role }).then(res => res.data),
  deleteUser: (id: number) =>
    api.delete<{ id: number; deletedPosts: number }>(`/admin/users/${id}`).then(res => res.data),
  posts: () => api.get<AdminPost[]>("/admin/posts").then(res => res.data),
  deletePost: (id: number) => api.delete<{ id: number }>(`/admin/posts/${id}`).then(res => res.data),
};

// "2026-12-07T21:16:48.43" → "2026-12-07 21:16"
export function formatDate(value: string | null): string {
  return value ? value.slice(0, 16).replace("T", " ") : "-";
}
