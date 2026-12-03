import axios from "axios";
import { useEffect, useState } from "react";
import api from "../api/api";

interface Post {
  id: number;
  title: string;
  content: string;
}

const PostList = () => {
  const [posts, setPosts] = useState<Post[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    api.get<Post[]>("/posts")
      .then(res => setPosts(res.data))
      .catch((e: unknown) => {
        if (axios.isAxiosError(e) && e.response) {
          setError(`HTTP ${e.response.status}`);
        } else {
          setError(e instanceof Error ? e.message : "알 수 없는 오류가 발생했습니다.");
        }
      });
  }, [])

  if (error) return <p>글을 불러오지 못했습니다.: {error}</p>
  if (posts.length === 0) return <p>글이 없습니다.</p>
 
  return(
    <div className="container">
      <ul>
        {posts.map(post => (
          <li key={post.id}>
            <b>{post.title}</b> - 
              <span style={{whiteSpace: 'pre-line'}}>{post.content}</span>
          </li>
        ))}
      </ul>
    </div>
  )
}

export default PostList;
