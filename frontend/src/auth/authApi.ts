import api from "../api/api";

export interface User {
  id: number;
  username: string;
  role: string;
  createdAt: string;
}

export interface LoginForm {
  username: string;
  password: string;
}

// 인증 관련 API 호출은 이 파일에만 모아 둔다. (JWT 전환 시 여기와 api.ts 만 수정)
export const authApi = {
  login: (form: LoginForm) => api.post<User>("/auth/login", form).then(res => res.data),
  logout: () => api.post("/auth/logout"),
  me: () => api.get<User>("/auth/me").then(res => res.data),
};
