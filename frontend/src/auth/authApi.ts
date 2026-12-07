import api from "../api/api";
import { tokenStorage } from "./tokenStorage";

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

interface LoginResponse {
  token: string;
  tokenType: string;
  expiresIn: number;
  user: User;
}

// 인증 관련 API 호출은 이 파일에만 모아 둔다.
export const authApi = {
  // 로그인 성공 시 토큰을 저장하고 사용자 정보를 돌려준다
  login: async (form: LoginForm) => {
    const { data } = await api.post<LoginResponse>("/auth/login", form);
    tokenStorage.set(data.token);
    return data.user;
  },
  // JWT 는 서버에 상태가 없으므로 토큰을 지우는 것이 곧 로그아웃
  logout: async () => {
    tokenStorage.clear();
  },
  hasToken: () => tokenStorage.get() !== null,
  signup: (form: LoginForm) => api.post<{ id: number }>("/signup", form).then(res => res.data),
  me: () => api.get<User>("/auth/me").then(res => res.data),
};
