package com.example.blog.post;

import com.example.blog.comment.CommentRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.NoSuchElementException;

/**
 * 글 조회/등록/수정/삭제. 수정은 작성자 본인만, 삭제는 작성자 본인 또는 ADMIN 만 가능하다.
 * (관리자가 내용을 고치면 작성자가 쓰지 않은 글이 작성자 이름으로 남으므로, 관리자는 삭제만 한다)
 * (권한·입력값 확인은 화면이 아니라 서버에서 한다. 버튼을 숨겨도 API 는 직접 호출할 수 있기 때문)
 */
@RequiredArgsConstructor
@Service
@Transactional(readOnly = true)
public class PostService {
    private static final int MAX_TITLE_LENGTH = 255;   // Post.title 컬럼 기본 길이
    private static final int MAX_CONTENT_LENGTH = 2000; // Post.content 컬럼 길이

    private final PostRepository postRepository;
    private final CommentRepository commentRepository;

    public List<PostResponse> findAll() {
        return postRepository.findAllByOrderByIdDesc().stream().map(PostResponse::from).toList();
    }

    public PostResponse findById(Long id) {
        return PostResponse.from(getPost(id));
    }

    @Transactional
    public PostResponse create(PostRequest request, String loginUsername) {
        validate(request);
        Post post = postRepository.save(new Post(request.title().trim(), request.content(), loginUsername));
        return PostResponse.from(post);
    }

    @Transactional
    public PostResponse update(Long id, PostRequest request, Authentication authentication) {
        validate(request);
        Post post = getPost(id);
        checkWriter(post, authentication);
        post.update(request.title().trim(), request.content());   // 변경 감지(dirty checking)로 UPDATE
        return PostResponse.from(post);
    }

    @Transactional
    public void delete(Long id, Authentication authentication) {
        Post post = getPost(id);
        checkOwnerOrAdmin(post, authentication);
        commentRepository.deleteByPostId(id);   // 댓글 먼저 삭제 (comments.post_id 외래 키)
        postRepository.delete(post);
    }

    private Post getPost(Long id) {
        return postRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("글을 찾을 수 없습니다."));
    }

    /** 제목 필수, 길이 제한. 넘으면 DB 오류(500) 대신 400 으로 알려 준다 */
    private static void validate(PostRequest request) {
        if (request.title() == null || request.title().isBlank()) {
            throw new IllegalArgumentException("제목을 입력하세요.");
        }
        if (request.title().trim().length() > MAX_TITLE_LENGTH) {
            throw new IllegalArgumentException("제목은 " + MAX_TITLE_LENGTH + "자까지 쓸 수 있습니다.");
        }
        if (request.content() != null && request.content().length() > MAX_CONTENT_LENGTH) {
            throw new IllegalArgumentException("내용은 " + MAX_CONTENT_LENGTH + "자까지 쓸 수 있습니다.");
        }
    }

    private void checkWriter(Post post, Authentication authentication) {
        if (!isWriter(post, authentication)) {
            throw new AccessDeniedException("작성자만 수정할 수 있습니다.");
        }
    }

    private void checkOwnerOrAdmin(Post post, Authentication authentication) {
        boolean isWriter = isWriter(post, authentication);
        boolean isAdmin = authentication.getAuthorities().stream()
                .anyMatch(a -> "ROLE_ADMIN".equals(a.getAuthority()));
        if (!isWriter && !isAdmin) {
            throw new AccessDeniedException("작성자 또는 관리자만 삭제할 수 있습니다.");
        }
    }

    private boolean isWriter(Post post, Authentication authentication) {
        return authentication.getName().equals(post.getWriter());
    }
}
