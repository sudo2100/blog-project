import { useState, type ChangeEvent, type FormEvent } from "react";
import { Link, useNavigate } from "react-router-dom";
import { getErrorMessage } from "../api/api";
import { authApi } from "./authApi";

interface SignupForm {
  username: string;
  password: string;
  passwordConfirm: string;
}

const Signup = () => {
  const [form, setForm] = useState<SignupForm>({ username: '', password: '', passwordConfirm: '' });
  const [error, setError] = useState<string | null>(null);
  const [submitting, setSubmitting] = useState(false);
  const navigate = useNavigate();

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
    if (form.password !== form.passwordConfirm) {
      setError("비밀번호가 일치하지 않습니다.");
      return;
    }
    setSubmitting(true);
    try {
      await authApi.signup({ username: form.username.trim(), password: form.password });
      // 가입 성공 → 로그인 페이지로 이동하면서 아이디를 미리 채워 준다
      navigate('/login', { replace: true, state: { signedUp: form.username.trim() } });
    } catch (err) {
      // 서버가 보낸 { error } 메시지(예: 이미 사용 중인 아이디입니다.)를 그대로 보여 준다
      setError(getErrorMessage(err));
    } finally {
      setSubmitting(false);
    }
  }

  return (
    <div className="mx-auto" style={{ maxWidth: 400 }}>
      <h2>회원가입</h2>
      {error && <div className="alert alert-danger">{error}</div>}
      <form onSubmit={handleSubmit}>
        <div className="mb-3">
          <label htmlFor="username" className="form-label">아이디</label>
          <input id="username" name="username" className="form-control" autoComplete="username"
            maxLength={30} value={form.username} onChange={handleChange} />
        </div>
        <div className="mb-3">
          <label htmlFor="password" className="form-label">비밀번호</label>
          <input id="password" name="password" type="password" className="form-control" autoComplete="new-password"
            value={form.password} onChange={handleChange} />
        </div>
        <div className="mb-3">
          <label htmlFor="passwordConfirm" className="form-label">비밀번호 확인</label>
          <input id="passwordConfirm" name="passwordConfirm" type="password" className="form-control" autoComplete="new-password"
            value={form.passwordConfirm} onChange={handleChange} />
        </div>
        <button type="submit" className="btn btn-primary w-100" disabled={submitting}>회원가입</button>
      </form>

      <p className="mt-3">
        이미 계정이 있으신가요? <Link to='/login'>로그인</Link>
      </p>
    </div>
  )
}

export default Signup;
