import { useEffect, useState } from "react";

const API_URL = import.meta.env.VITE_API_URL

interface Post {
  id: number;
  title: string;
  content: string;
}

const PostList = () => {
  const [posts, setPosts] = useState<Post[]>([]);
  const [error, setError] = useState<string | null>(null);

  useEffect(() => {
    fetch(`${API_URL}/api/posts`)
      .then(res => {
        if(!res.ok) throw new Error(`HTTP ${res.status}`);
        return res.json();
      })
      .then(setPosts)
      .catch((e: unknown) => {
        setError(e instanceof Error ? e.message : "알 수 없는 오류가 발생했습니다.");
      });
  }, [])

  if (error) return <p>글을 불러오지 못했습니다.: {error}</p>
  if (posts.length === 0) return <p>글이 없습니다.</p>
 
  return(
    <div>
      <ul>
        {posts.map(post => (
          <li key={post.id}>
            <b>{post.title}</b> - {post.content}
          </li>
        ))}
      </ul>
    </div>
  )
}

export default PostList;
