import { useEffect, useState } from "react";
import api, { getErrorMessage } from "../api/api";
import { Link } from "react-router-dom";

export interface Post {
  id: number;
  title: string;
  content: string;
  writer: string | null;
  createdAt: string | null;
}

const PostList = () => {
  const [posts, setPosts] = useState<Post[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api.get<Post[]>("/posts")
      .then(res => setPosts(res.data))
      .catch(err => setError(getErrorMessage(err)));
  }, [])

  if (error) return <p>글을 불러오지 못했습니다.: {error}</p>
  if (posts.length === 0) return <p>글이 없습니다.</p>
 
  return(
    <div className="container">
      <ul>
        {posts.map(post => (
          <li key={post.id}>
            <b><Link to={`/posts/${post.id}`}>{post.title}</Link> </b> -
            <span style={{whiteSpace: 'pre-line'}}>{post.content}</span>
          </li>
        ))}
      </ul>
    </div>
  )
}

export default PostList;
