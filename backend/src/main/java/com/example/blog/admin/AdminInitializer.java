package com.example.blog.admin;

import com.example.blog.user.User;
import com.example.blog.user.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;

/**
 * 시작 시 관리자 계정이 없으면 하나 만든다 (개발용 H2 는 재시작마다 비워지므로).
 * 운영에서는 ADMIN_PASSWORD 환경변수로 비밀번호를 반드시 바꿀 것.
 */
@RequiredArgsConstructor
@Component
public class AdminInitializer implements ApplicationRunner {
    private final UserRepository userRepository;
    private final PasswordEncoder passwordEncoder;

    @Value("${admin.username:admin}")
    private String username;

    @Value("${admin.password:admin1234}")
    private String password;

    @Override
    public void run(ApplicationArguments args) {
        if (userRepository.existsByUsername(username)) {
            return;
        }
        userRepository.save(User.builder()
                .username(username)
                .password(passwordEncoder.encode(password))
                .role("ADMIN")
                .build());
    }
}
