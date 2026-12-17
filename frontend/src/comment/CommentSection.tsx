
import {useState, useEffect} from 'react';
import {useLocation, Link} from 'react-router-dom';
import {useAuth} from '../auth/AuthContext';
import {type Comment, commentApi} from './commentApi';
import {getErrorMessage} from '../api/api';
import {formatDate} from '../utils/dateUtils';

const MAX_LENGTH = 500;

const CommentSection = ({postId}: {postId: number}) => {
  const {user} = useAuth();
  const location = useLocation();
  const [comments, setComments] = useState<Comment[]>([]);
  const [content, setContent] = useState('');
  const [editingId, setEditingId] = useState<number | null>(null);
  const [editContent, setEditContent] = useState('');
  const [error, setError] = useState<string | null>(null);

  // 댓글 목록을 가져오는 useEffect
  useEffect(() => {
    commentApi.list(postId)
      .then(setComments)
      .catch(err => setError(getErrorMessage(err)));
  }, [postId]);

  // 버튼 보이기(최종 검사는 서버가 한다): 수정은 작성자만, 삭제는 작성자와 관리자만
  const canEdit = (comment: Comment) => user?.username === comment.writer;
  const canDelete = (comment: Comment) => 
    user?.username === comment.writer || user?.role === 'ADMIN';

  // 댓글 작성
  const handleCreate = async (e: React.FormEvent<HTMLFormElement>) => {
    e.preventDefault();
    if (!content.trim()) return;
    try {
      const saved = await commentApi.create(postId, content);
      setComments(prev => [...prev, saved]);
      setContent('');
      setError(null);
    } catch (err) {
      setError(getErrorMessage(err));
    }
  }

  const startEdit = (comment: Comment) => {
    setEditingId(comment.id);
    setEditContent(comment.content);
  }

  // 댓글 수정
  const handleUpdate = async (id: number, newContent: string) => {
    try {
      const updated = await commentApi.update(id, newContent);
      setComments(prev => prev.map(comment => comment.id === id ? updated : comment));
      setEditingId(null);
      setEditContent('');
      setError(null);
    } catch (err) {
      setError(getErrorMessage(err));
    }
  }

  // 댓글 삭제
  const handleDelete = async (id: number) => {  
    if (!window.confirm('댓글을 삭제하시겠습니까?')) return;
    try {
      await commentApi.remove(id);
      setComments(prev => prev.filter(comment => comment.id !== id));
      setError(null);
    } catch (err) {
      setError(getErrorMessage(err));
    }
  }

  return (
    <section className="mt-4">
      <h5 className="mb-3">댓글 <span className="text-muted">{comments.length}</span></h5>
      {error && <div className="alert alert-danger">{error}</div>}

      <ul className="list-group mb-3">
        {comments.length === 0 && <li className="list-group-item text-muted">첫 댓글을 남겨 보세요.</li>}
        {comments.map(c => (
          <li key={c.id} className="list-group-item">
            <div className="d-flex justify-content-between align-items-center">
              <span>
                <b>{c.writer}</b>
                <small className="text-muted ms-2">
                  {formatDate(c.createdAt)}{c.updatedAt !== c.createdAt && " (수정됨)"}
                </small>
              </span>
              {editingId !== c.id && (
                <span>
                  {canEdit(c) && <button type="button" className="btn btn-sm btn-link" onClick={() => startEdit(c)}>수정</button>}
                  {canDelete(c) && <button type="button" className="btn btn-sm btn-link text-danger" onClick={() => handleDelete(c.id)}>삭제</button>}
                </span>
              )}
            </div>
            {editingId === c.id ? (
              <div className="mt-2">
                <textarea className="form-control mb-2" rows={2} maxLength={MAX_LENGTH}
                  value={editContent} onChange={e => setEditContent(e.target.value)} />
                <button type="button" className="btn btn-sm btn-primary me-1" onClick={() => handleUpdate(c.id, editContent)}>저장</button>
                <button type="button" className="btn btn-sm btn-secondary" onClick={() => setEditingId(null)}>취소</button>
              </div>
            ) : (
              <p className="mb-0 mt-1" style={{ whiteSpace: "pre-line" }}>{c.content}</p>
            )}
          </li>
        ))}
      </ul>

      {user ? (
        <form onSubmit={handleCreate}>
          <textarea className="form-control mb-2" rows={3} maxLength={MAX_LENGTH}
            placeholder="댓글을 입력하세요" value={content} onChange={e => setContent(e.target.value)} />
          <div className="d-flex justify-content-between align-items-center">
            <small className="text-muted">{content.length} / {MAX_LENGTH}</small>
            <button type="submit" className="btn btn-primary btn-sm" disabled={!content.trim()}>등록</button>
          </div>
        </form>
      ) : (
        <p className="text-muted">
          댓글을 쓰려면 <Link to="/login" state={{ from: location.pathname }}>로그인</Link>하세요.
        </p>
      )}
    </section>
  );
}

export default CommentSection;