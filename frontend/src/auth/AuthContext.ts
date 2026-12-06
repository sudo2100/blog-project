import { createContext, useContext } from "react";
import type { LoginForm, User } from "./authApi";

export interface AuthContextValue {
  user: User | null;
  loading: boolean;
  login: (form: LoginForm) => Promise<void>;
  logout: () => Promise<void>;
}

export const AuthContext = createContext<AuthContextValue | null>(null);

export function useAuth(): AuthContextValue {
  const ctx = useContext(AuthContext);
  if (!ctx) throw new Error("useAuth 는 AuthProvider 안에서만 사용할 수 있습니다.");
  return ctx;
}
