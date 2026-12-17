
import api from '../api/api';

// 댓글 타입 정의
export interface Comment{
  id: number;
  postId: number;
  content: string;
  writer: string;
  createdAt: string;
  updatedAt: string;
}

// 댓글 API 정의
export const commentApi = {
  list: (postId: number) => 
    api.get<Comment[]>(`/posts/${postId}/comments`).then(res => res.data),
  create: (postId: number, content: string) => 
    api.post<Comment>(`/posts/${postId}/comments`, {content}).then(res => res.data),
  update: (id: number, content: string) => 
    api.put<Comment>(`/comments/${id}`, {content}).then(res => res.data),
  remove: (id: number) => 
    api.delete<{id: number}>(`/comments/${id}`).then(res => res.data),
};