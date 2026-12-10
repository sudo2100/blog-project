import type { User } from "../auth/authApi";
import type { Post } from "./PostList";

// 화면에서 수정/삭제 버튼을 보여줄지 정한다. (실제 권한 확인은 서버에서 한다)
export function canEditPost(user: User | null, post: Post): boolean {
  if (!user) return false;
  return user.role === "ADMIN" || user.username === post.writer;
}
