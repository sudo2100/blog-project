import { useState, type ChangeEvent, type FormEvent } from "react";
import { useLocation, useNavigate, Link } from "react-router-dom";
import { getErrorMessage } from "../api/api";
import { useAuth } from "./AuthContext";
import type { LoginForm } from "./authApi";

const Login = () => {
  const location = useLocation();
  // from: 로그인이 필요해서 넘어온 경우 돌아갈 주소 / signedUp: 회원가입 직후 넘어온 아이디
  const state = location.state as { from?: string, signedUp?: string } | null;
  const [form, setForm] = useState<LoginForm>({ username: state?.signedUp ?? '', password: '' });
  const [error, setError] = useState<string | null>(null);
  const { login } = useAuth();
  const navigate = useNavigate();
  // 로그인이 필요해서 넘어온 경우, 로그인 후 원래 페이지로 돌려보낸다
  const from = state?.from ?? '/';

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
      {state?.signedUp && !error && <div className="alert alert-success">회원가입이 완료되었습니다. 로그인해 주세요.</div>}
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

      {/* 회원 가입 링크 */}
      <p className="signup-link mt-3">
        아직 계정이 없으신가요? <Link to='/signup'>회원가입</Link>
      </p>
    </div>
  )
}

export default Login;
