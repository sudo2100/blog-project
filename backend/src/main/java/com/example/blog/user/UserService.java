package com.example.blog.user;

import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@RequiredArgsConstructor
@Service
public class UserService {
    private static final int MAX_USERNAME_LENGTH = 30;  // User.username 컬럼 길이
    private static final int MIN_PASSWORD_LENGTH = 4;

    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Transactional
    public Long save(AddUserRequest request){
        String username = request.getUsername() == null ? "" : request.getUsername().trim();
        String password = request.getPassword() == null ? "" : request.getPassword();
        if(username.isEmpty() || password.isBlank()){
            throw new IllegalArgumentException("아이디와 비밀번호를 입력하세요.");
        }
        // 화면의 maxLength 는 Postman 으로 우회할 수 있으므로 서버에서도 검사한다 (안 하면 DB 오류 500)
        if(username.length() > MAX_USERNAME_LENGTH){
            throw new IllegalArgumentException("아이디는 " + MAX_USERNAME_LENGTH + "자까지 쓸 수 있습니다.");
        }
        if(password.length() < MIN_PASSWORD_LENGTH){
            throw new IllegalArgumentException("비밀번호는 " + MIN_PASSWORD_LENGTH + "자 이상이어야 합니다.");
        }
        if(userRepository.existsByUsername(username)){
            throw new IllegalArgumentException("이미 사용 중인 아이디입니다.");
        }
        User user = User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .role("USER")
                .build();
        return userRepository.save(user).getId();
    }
}
