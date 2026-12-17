package com.example.blog.comment;

import com.example.blog.post.Post;
import com.example.blog.post.PostRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

@Transactional(readOnly = true)
@RequiredArgsConstructor
@Service
public class CommentService {
    private static final int MAX_LENGTH = 500;
    private final CommentRepository commentRepository;
    private final PostRepository postRepository;

    // 댓글 목록
    public List<CommentResponse> findByPost(Long postId){
        if(!postRepository.existsById(postId)){
            throw new NoSuchElementException("글을 찾을 수 없습니다.");
        }
        return commentRepository.findByPostIdOrderByIdAsc(postId).stream()
                .map(CommentResponse::from).toList();
    }

    // 댓글 쓰기
    @Transactional
    public CommentResponse create(Long postId, String content, String loginUsername){
        Post post = postRepository.findById(postId)
                .orElseThrow(() -> new NoSuchElementException("글을 찾을 수 없습니다."));
        Comment comment = commentRepository.save(new Comment(post, validate(content), loginUsername));
        return CommentResponse.from(comment);
    }

    // 댓글 수정
    @Transactional
    public CommentResponse update(Long commentId, String content, String loginUsername) {
        Comment comment = getComment(commentId);
        if(!comment.getWriter().equals(loginUsername)){
            throw new AccessDeniedException("작성자만 수정할 수 있습니다.");
        }
        comment.changeContent(validate(content));
        commentRepository.flush();
        return CommentResponse.from(comment);
    }

    // 댓글 삭제
    @Transactional
    public void delete(Long commentId, String loginUsername, boolean admin){
        Comment comment = getComment(commentId);
        if(!admin && !comment.getWriter().equals(loginUsername)){
            throw new AccessDeniedException("작성자 또는 관리자만 삭제할 수 있습니다.");
        }
        commentRepository.delete(comment);
    }

    private Comment getComment(Long commentId){
        return commentRepository.findById(commentId)
                .orElseThrow(() -> new NoSuchElementException("댓글을 찾을 수 없습니다."));
    }

    private static String validate(String content){
        String value = content == null ? "" : content.trim();
        if(value.isEmpty()){
            throw new IllegalArgumentException("댓글 내용을 입력해 주세요");
        }
        if(value.length() > MAX_LENGTH){
            throw new IllegalArgumentException("댓글은 " + MAX_LENGTH + "자까지 쓸 수 있습니다.");
        }
        return value;
    }
}
