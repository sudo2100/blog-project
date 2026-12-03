import { useEffect, useState } from "react";
import { Link, useNavigate, useParams } from "react-router-dom";
import type { Post } from "./PostList";
import api, { getErrorMessage } from "../api/api";

const PostDetail = () => {
  const {id} = useParams();
  const [post, setPost] = useState<Post | null>(null);
  const [error, setError] = useState<string | null>(null);

  const navigate = useNavigate();

  useEffect(() => {
    api.get<Post>(`/posts/${id}`)
      .then(res => setPost(res.data))
      .catch(err => setError(getErrorMessage(err)));
  }, [id]);

  if(error) return <p className="text-danger">{error}</p>
  if(!post) return <p className="text-muted">불러오는 중...</p>

  return(
    <div className="mx-auto" style={{maxWidth: 640}}>
      <article className="border rounded p-4">
        <header className="mb-4">
          <h2>{post.title}</h2>
        </header>

        <section className="mb-5">
          <p className="fs-5" style={{whiteSpace: 'pre-line'}}>{post.content}</p>
        </section>

        <Link to='/posts' className="btn btn-secondary btn-sm me-1">목록</Link>
      </article>

    </div>
  )
}

export default PostDetail;