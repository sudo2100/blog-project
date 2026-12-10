import { useEffect, useState, type ChangeEvent, type FormEvent } from "react";
import { useNavigate, useParams } from "react-router-dom";
import api, { getErrorMessage } from "../api/api";
import { useAuth } from "../auth/AuthContext";
import type { Post } from "./PostList";
import { canEditPost } from "./postPermission";

interface PostForm{
  title: string;
  content: string;
}

const PostEdit = () => {
  const {id} = useParams();
  const { user } = useAuth();
  const navigate = useNavigate();
  const [form, setForm] = useState<PostForm | null>(null);
  const [error, setError] = useState<string | null>(null);

  // 기존 글을 불러와 폼에 채운다
  useEffect(() => {
    api.get<Post>(`/posts/${id}`)
      .then(res => {
        if(!canEditPost(user, res.data)){
          setError("작성자 또는 관리자만 수정할 수 있습니다.");
          return;
        }
        setForm({ title: res.data.title, content: res.data.content ?? '' });
      })
      .catch(err => setError(getErrorMessage(err)));
  }, [id, user]);

  const handleChange = (e: ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
    const { name, value } = e.target;
    setForm(prev => prev && ({...prev, [name]: value}))
  }

  const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    if(!form) return;
    if(!form.title.trim()){
      alert("제목을 입력하세요.");
      return;
    }

    try{
      await api.put<Post>(`/posts/${id}`, form);
      alert("수정되었습니다.");
      navigate(`/posts/${id}`);
    }catch(err){
      alert(getErrorMessage(err));
    }
  }

  if(error) return <p className="text-danger">{error}</p>
  if(!form) return <p className="text-muted">불러오는 중...</p>

  return(
    <div className="mx-auto" style={{maxWidth: 640}}>
      <h2>글수정</h2>
      <form onSubmit={handleSubmit}>
        <div className="mb-3">
          <label htmlFor="title" className="form-label">제목</label>
          <input id='title' name="title" className="form-control"
              value={form.title} onChange={handleChange} />
        </div>
        <div className="mb-3">
          <label htmlFor="content" className="form-label">글내용</label>
          <textarea id='content' name="content" className="form-control" rows={8}
              value={form.content} onChange={handleChange} />
        </div>
        <button type="submit" className="btn btn-primary me-1">수정</button>
        <button type="button" className="btn btn-secondary" onClick={() => navigate(-1)}>취소</button>
      </form>
    </div>
  )
}

export default PostEdit;
