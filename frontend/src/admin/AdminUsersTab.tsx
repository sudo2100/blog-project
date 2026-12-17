import { useCallback, useEffect, useState } from "react";
import { getErrorMessage } from "../api/api";
import { useAuth } from "../auth/AuthContext";
import type { User } from "../auth/authApi";
import { adminApi, type Role } from "./adminApi";
import { formatDate } from "../utils/dateUtils";
import RoleBadge from "./RoleBadge";

const AdminUsersTab = () => {
  const { user: me } = useAuth();
  const [users, setUsers] = useState<User[] | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);

  const load = useCallback(() => {
    adminApi.users()
      .then(setUsers)
      .catch(err => setError(getErrorMessage(err)));
  }, []);

  useEffect(load, [load]);

  const handleRoleChange = async (target: User, role: Role) => {
    if (target.role === role) return;
    if (!confirm(`${target.username} 회원의 권한을 ${role}(으)로 변경할까요?`)) return;
    try {
      const updated = await adminApi.changeRole(target.id, role);
      setUsers(prev => prev?.map(u => u.id === updated.id ? updated : u) ?? null);
      setError(null);
      setMessage(`${updated.username} 회원의 권한을 ${updated.role}(으)로 변경했습니다. (다시 로그인하면 적용)`);
    } catch (err) {
      setMessage(null);
      setError(getErrorMessage(err));
    }
  }

  const handleDelete = async (target: User) => {
    if (!confirm(`${target.username} 회원을 삭제할까요?\n이 회원이 쓴 글도 함께 삭제됩니다.`)) return;
    try {
      const { deletedPosts } = await adminApi.deleteUser(target.id);
      setUsers(prev => prev?.filter(u => u.id !== target.id) ?? null);
      setError(null);
      setMessage(`${target.username} 회원과 작성 글 ${deletedPosts}개를 삭제했습니다.`);
    } catch (err) {
      setMessage(null);
      setError(getErrorMessage(err));
    }
  }

  if (!users) return error ? <div className="alert alert-danger">{error}</div> : <p className="text-muted">불러오는 중...</p>;

  return (
    <>
      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-danger">{error}</div>}
      <p className="text-muted">전체 {users.length}명</p>
      <table className="table align-middle">
        <thead>
          <tr><th style={{ width: 70 }}>번호</th><th>아이디</th><th>권한</th><th>가입일</th><th style={{ width: 220 }}>관리</th></tr>
        </thead>
        <tbody>
          {users.map(u => {
            const isMe = u.username === me?.username;
            return (
              <tr key={u.id}>
                <td>{u.id}</td>
                <td>{u.username}{isMe && <span className="text-muted ms-1">(나)</span>}</td>
                <td><RoleBadge role={u.role} /></td>
                <td>{formatDate(u.createdAt)}</td>
                <td>
                  {/* 자기 자신의 권한 변경·삭제는 서버에서도 막지만 버튼도 숨긴다 */}
                  {!isMe && (
                    <div className="d-flex gap-1">
                      <select className="form-select form-select-sm" style={{ width: 100 }} aria-label="권한"
                        value={u.role} onChange={e => handleRoleChange(u, e.target.value as Role)}>
                        <option value="USER">USER</option>
                        <option value="ADMIN">ADMIN</option>
                      </select>
                      <button type="button" className="btn btn-sm btn-outline-danger" onClick={() => handleDelete(u)}>삭제</button>
                    </div>
                  )}
                </td>
              </tr>
            );
          })}
        </tbody>
      </table>
    </>
  );
}

export default AdminUsersTab;
