import type { ReactNode } from "react";
import { Link, Navigate, useLocation } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

// 관리자만 볼 수 있는 페이지를 감싼다. 비로그인 → /login, USER → 403 안내
// (화면 보호는 편의 기능이고, 실제 보호는 서버의 /api/admin/** 권한 검사가 한다)
const RequireAdmin = ({ children }: { children: ReactNode }) => {
  const { user, loading } = useAuth();
  const location = useLocation();

  if (loading) return null;
  if (!user) return <Navigate to="/login" replace state={{ from: location.pathname }} />;
  if (user.role !== "ADMIN") {
    return (
      <div className="text-center py-5">
        <h2>403</h2>
        <p className="text-muted">관리자만 접근할 수 있는 페이지입니다.</p>
        <Link to="/" className="btn btn-secondary btn-sm">홈으로</Link>
      </div>
    );
  }
  return <>{children}</>;
}

export default RequireAdmin;
