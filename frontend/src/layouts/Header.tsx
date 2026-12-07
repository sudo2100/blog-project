import { Link, useNavigate } from "react-router-dom";
import { useAuth } from "../auth/AuthContext";

const Header = () => {
  const { user, logout } = useAuth();
  const navigate = useNavigate();

  const handleLogout = async () => {
    await logout();
    navigate('/');
  }

  return(
    <div className="p-5 mb-4 text-center bg-light position-relative">
      <h1 className="mb-0">
        <Link to='/' 
          className="text-reset text-decoration-none">
            My Board
        </Link>
      </h1>
      <div className="position-absolute top-0 end-0 p-3">
        {user ? (
          <>
            <span className="me-2">{user.username}님</span>
            {user.role === "ADMIN" && (
              <Link to='/admin' className="btn btn-sm btn-outline-danger me-1">관리자</Link>
            )}
            <button className="btn btn-sm btn-outline-secondary" onClick={handleLogout}>로그아웃</button>
          </>
        ) : (
          <>
            <Link to='/login' className="btn btn-sm btn-outline-primary me-1">로그인</Link>
            <Link to='/signup' className="btn btn-sm btn-primary">회원가입</Link>
          </>
        )}
      </div>
    </div>
  )
}

export default Header;
