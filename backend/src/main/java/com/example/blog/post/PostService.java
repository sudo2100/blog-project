package com.example.blog.post;

import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.NoSuchElementException;

/**
 * 글 수정/삭제. 작성자 본인 또는 ADMIN 만 가능하다.
 * (권한 확인은 화면이 아니라 서버에서 한다. 버튼을 숨겨도 API 는 직접 호출할 수 있기 때문)
 */
@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class PostService {
    private final PostRepository postRepository;

    @Transactional
    public Post update(Long id, PostRequest request, Authentication authentication) {
        if (request.title() == null || request.title().isBlank()) {
            throw new IllegalArgumentException("제목을 입력하세요.");
        }
        Post post = getPost(id);
        checkOwnerOrAdmin(post, authentication);
        post.update(request.title(), request.content());   // 변경 감지(dirty checking)로 UPDATE
        return post;
    }

    @Transactional
    public void delete(Long id, Authentication authentication) {
        Post post = getPost(id);
        checkOwnerOrAdmin(post, authentication);
        // 댓글 기능이 생기면 여기서 글의 댓글을 먼저 삭제해야 한다 (commentRepository.deleteByPostId)
        postRepository.delete(post);
    }

    private Post getPost(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("글을 찾을 수 없습니다."));
    }

    private void checkOwnerOrAdmin(Post post, Authentication authentication) {
        boolean isWriter = authentication.getName().equals(post.getWriter());
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (!isWriter && !isAdmin) {
            throw new AccessDeniedException("작성자 또는 관리자만 수정/삭제할 수 있습니다.");
        }
    }
}
