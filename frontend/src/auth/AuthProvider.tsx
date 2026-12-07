import { useCallback, useEffect, useState, type ReactNode } from "react";
import { authApi, type LoginForm, type User } from "./authApi";
import { AuthContext } from "./AuthContext";

const AuthProvider = ({ children }: { children: ReactNode }) => {
  const [user, setUser] = useState<User | null>(null);
  const [loading, setLoading] = useState(authApi.hasToken());

  // 새로고침해도 저장된 토큰이 유효하면 로그인 상태를 복원
  useEffect(() => {
    if (!authApi.hasToken()) return;
    authApi.me()
      .then(setUser)
      .catch(() => setUser(null))
      .finally(() => setLoading(false));
  }, []);

  const login = useCallback(async (form: LoginForm) => {
    setUser(await authApi.login(form));
  }, []);

  const logout = useCallback(async () => {
    await authApi.logout();
    setUser(null);
  }, []);

  return (
    <AuthContext.Provider value={{ user, loading, login, logout }}>
      {children}
    </AuthContext.Provider>
  );
};

export default AuthProvider;
