import { useState, type ChangeEvent, type FormEvent } from "react";
import { useNavigate } from "react-router-dom";
import api, { isUnauthorized } from "../api/api";

interface PostForm{
  title: string;
  content: string;
}

const PostWrite = () => {
  const [form, setForm] = useState<PostForm>({
    title: '',
    content: ''
  });

  const navigate = useNavigate();

  const handleChange = (e: ChangeEvent<HTMLInputElement | HTMLTextAreaElement>) => {
    const { name, value } = e.target;
    setForm(prev => ({...prev, [name]: value}))
  }

  const handleSubmit = async (e: FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    if(!form.title.trim()){
      alert("제목을 입력하세요.");
      return;
    }

    try{
      await api.post<PostForm>('/posts', form);
      alert("등록되었습니다.");
      navigate('/posts');

    }catch(err){
      if(isUnauthorized(err)){
        alert("로그인이 필요합니다.");
        navigate('/login', { state: { from: '/post/new' } });
        return;
      }
      alert("글 등록 중 오류 발생!")
    }
  }

  return(
    <div className="mx-auto" style={{maxWidth: 640}}>
      <h2>글쓰기</h2>
      <form onSubmit={handleSubmit}>
        <div className="mb-3">
          <label htmlFor="title" className="form-label">제목</label>
          <input id='title' name="title" className="form-control" 
              value={form.title} onChange={handleChange} />
        </div>
        <div className="mb-3">
          <label htmlFor="content" className="form-label">글내용</label>
          <textarea id='content' name="content" className="form-control" 
              value={form.content} onChange={handleChange} />
        </div>
        <button type="submit" className="btn btn-primary me-1">등록</button>
        <button className="btn btn-secondary" onClick={() => navigate(-1)}>취소</button>
      </form>
    </div>
  )
}

export default PostWrite;