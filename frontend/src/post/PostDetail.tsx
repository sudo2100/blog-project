import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import type { Post } from "./PostList";
import api, { getErrorMessage } from "../api/api";
import { useAuth } from "../auth/AuthContext";
import { canDeletePost, canEditPost } from "./postPermission";
import CommentSection from "../comment/CommentSection";

const PostDetail = () => {
  const {id} = useParams();
  const [post, setPost] = useState<Post | null>(null);
  const [error, setError] = useState<string | null>(null);
  const { user } = useAuth();
  const navigate = useNavigate();


  useEffect(() => {
    api.get<Post>(`/posts/${id}`)
      .then(res => setPost(res.data))
      .catch(err => setError(getErrorMessage(err)));
  }, [id]);

  const handleDelete = async () => {
    if(!confirm("이 글을 삭제할까요?")) return;
    try{
      await api.delete(`/posts/${id}`);
      alert("삭제되었습니다.");
      navigate('/posts');
    }catch(err){
      alert(getErrorMessage(err));
    }
  }

  if(error) return <p className="text-danger">{error}</p>
  if(!post) return <p className="text-muted">불러오는 중...</p>

  return(
    <div className="mx-auto" style={{maxWidth: 640}}>
      <article className="border rounded p-4">
        <header className="mb-4">
          <h2>{post.title}</h2>
          {post.writer && <small className="text-muted">작성자: {post.writer}</small>}
        </header>

        <section className="mb-5">
          <p className="fs-5" style={{whiteSpace: 'pre-line'}}>{post.content}</p>
        </section>

        <Link to='/posts' className="btn btn-secondary btn-sm me-1">목록</Link>
        {canEditPost(user, post) && (
          <Link to={`/posts/${post.id}/edit`} className="btn btn-primary btn-sm me-1">수정</Link>
        )}
        {canDeletePost(user, post) && (
          <button className="btn btn-danger btn-sm" onClick={handleDelete}>삭제</button>
        )}

        {/* 댓글 섹션 */}
        <CommentSection postId={post.id} />
      </article>
    </div>
  )
}

export default PostDetail;
