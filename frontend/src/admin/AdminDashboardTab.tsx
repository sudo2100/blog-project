import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getErrorMessage } from "../api/api";
import { adminApi, type AdminDashboard } from "./adminApi";
import { formatDate } from "../utils/dateUtils";
import RoleBadge from "./RoleBadge";

const AdminDashboardTab = () => {
  const [data, setData] = useState<AdminDashboard | null>(null);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    adminApi.dashboard()
      .then(setData)
      .catch(err => setError(getErrorMessage(err)));
  }, []);

  if (error) return <div className="alert alert-danger">{error}</div>;
  if (!data) return <p className="text-muted">불러오는 중...</p>;

  return (
    <>
      <div className="row g-3 mb-4">
        <div className="col-sm-6">
          <div className="card text-center">
            <div className="card-body">
              <div className="text-muted">전체 회원</div>
              <div className="display-6">{data.userCount}</div>
            </div>
          </div>
        </div>
        <div className="col-sm-6">
          <div className="card text-center">
            <div className="card-body">
              <div className="text-muted">전체 글</div>
              <div className="display-6">{data.postCount}</div>
            </div>
          </div>
        </div>
      </div>

      <h5>최근 글</h5>
      {data.recentPosts.length === 0 ? <p className="text-muted">글이 없습니다.</p> : (
        <table className="table table-sm align-middle mb-4">
          <thead><tr><th style={{ width: 70 }}>번호</th><th>제목</th><th>글쓴이</th><th>작성일</th></tr></thead>
          <tbody>
            {data.recentPosts.map(p => (
              <tr key={p.id}>
                <td>{p.id}</td>
                <td><Link to={`/posts/${p.id}`}>{p.title}</Link></td>
                <td>{p.writer ?? "-"}</td>
                <td>{formatDate(p.createdAt)}</td>
              </tr>
            ))}
          </tbody>
        </table>
      )}

      <h5>최근 가입 회원</h5>
      <table className="table table-sm align-middle">
        <thead><tr><th style={{ width: 70 }}>번호</th><th>아이디</th><th>권한</th><th>가입일</th></tr></thead>
        <tbody>
          {data.users.slice(0, 5).map(u => (
            <tr key={u.id}>
              <td>{u.id}</td>
              <td>{u.username}</td>
              <td><RoleBadge role={u.role} /></td>
              <td>{formatDate(u.createdAt)}</td>
            </tr>
          ))}
        </tbody>
      </table>
    </>
  );
}

export default AdminDashboardTab;
