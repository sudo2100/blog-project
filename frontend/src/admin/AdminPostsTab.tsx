import { useEffect, useState } from "react";
import { Link } from "react-router-dom";
import { getErrorMessage } from "../api/api";
import { adminApi, type AdminPost } from "./adminApi";
import { formatDate } from "../utils/dateUtils";

const AdminPostsTab = () => {
  const [posts, setPosts] = useState<AdminPost[] | null>(null);
  const [error, setError] = useState<string | null>(null);
  const [message, setMessage] = useState<string | null>(null);

  useEffect(() => {
    adminApi.posts()
      .then(setPosts)
      .catch(err => setError(getErrorMessage(err)));
  }, []);

  const handleDelete = async (post: AdminPost) => {
    if (!confirm(`"${post.title}" 글을 삭제할까요?`)) return;
    try {
      await adminApi.deletePost(post.id);
      setPosts(prev => prev?.filter(p => p.id !== post.id) ?? null);
      setError(null);
      setMessage(`${post.id}번 글을 삭제했습니다.`);
    } catch (err) {
      setMessage(null);
      setError(getErrorMessage(err));
    }
  }

  if (!posts) return error ? <div className="alert alert-danger">{error}</div> : <p className="text-muted">불러오는 중...</p>;

  return (
    <>
      {message && <div className="alert alert-success">{message}</div>}
      {error && <div className="alert alert-danger">{error}</div>}
      <p className="text-muted">전체 {posts.length}개</p>
      {posts.length === 0 ? <p className="text-muted">글이 없습니다.</p> : (
        <table className="table align-middle">
          <thead>
            <tr><th style={{ width: 70 }}>번호</th><th>제목</th><th>글쓴이</th><th>작성일</th><th style={{ width: 80 }}>관리</th></tr>
          </thead>
          <tbody>
            {posts.map(p => (
              <tr key={p.id}>
                <td>{p.id}</td>
                <td><Link to={`/posts/${p.id}`}>{p.title}</Link></td>
                <td>{p.writer ?? "-"}</td>
                <td>{formatDate(p.createdAt)}</td>
                <td><button type="button" className="btn btn-sm btn-outline-danger" onClick={() => handleDelete(p)}>삭제</button></td>
              </tr>
            ))}
          </tbody>
        </table>
      )}
    </>
  );
}

export default AdminPostsTab;
