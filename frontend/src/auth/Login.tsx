import { useState, type ChangeEvent, type FormEvent } from "react";
import { useLocation, useNavigate } from "react-router-dom";
import { getErrorMessage } from "../api/api";
import { useAuth } from "./AuthContext";
import type { LoginForm } from "./authApi";

const Login = () => {
  const [form, setForm] = useState<LoginForm>({ username: '', password: '' });
  const [error, setError] = useState<string | null>(null);
  const { login } = useAuth();
  const navigate = useNavigate();
  const location = useLocation();
  // 로그인이 필요해서 넘어온 경우, 로그인 후 원래 페이지로 돌려보낸다
  const from = (location.state as { from?: string } | null)?.from ?? '/';

  const handleChange = (e: ChangeEvent<HTMLInputElement>) => {
    const { name, value } = e.target;
    setForm(prev => ({ ...prev, [name]: value }));
  }

  const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    if (!form.username.trim() || !form.password) {
      setError("아이디와 비밀번호를 입력하세요.");
      return;
    }
    try {
      await login(form);
      navigate(from, { replace: true });
    } catch (err) {
      setError(getErrorMessage(err));
    }
  }

  return (
    <div className="mx-auto" style={{ maxWidth: 400 }}>
      <h2>로그인</h2>
      {error && <div className="alert alert-danger">{error}</div>}
      <form onSubmit={handleSubmit}>
        <div className="mb-3">
          <label htmlFor="username" className="form-label">아이디</label>
          <input id="username" name="username" className="form-control" autoComplete="username"
            value={form.username} onChange={handleChange} />
        </div>
        <div className="mb-3">
          <label htmlFor="password" className="form-label">비밀번호</label>
          <input id="password" name="password" type="password" className="form-control" autoComplete="current-password"
            value={form.password} onChange={handleChange} />
        </div>
        <button type="submit" className="btn btn-primary w-100">로그인</button>
      </form>
    </div>
  )
}

export default Login;
