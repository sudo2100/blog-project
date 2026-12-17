package com.example.blog.user;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.*;

@SpringBootTest
@Transactional
class UserServiceTests {
    @Autowired UserService userService;
    @Autowired UserRepository userRepository;

    private AddUserRequest request(String username, String password) {
        AddUserRequest request = new AddUserRequest();
        request.setUsername(username);
        request.setPassword(password);
        return request;
    }

    @Test
    void 가입하면_USER_권한으로_저장된다() {
        Long id = userService.save(request(" newbie ", "pass1234"));
        User user = userRepository.findById(id).orElseThrow();
        assertEquals("newbie", user.getUsername());   // 앞뒤 공백 제거
        assertEquals("USER", user.getRole());
        assertNotEquals("pass1234", user.getPassword()); // BCrypt 로 암호화
    }

    @Test
    void 아이디가_30자를_넘으면_가입할_수_없다() {
        assertThrows(IllegalArgumentException.class, () -> userService.save(request("a".repeat(31), "pass1234")));
    }

    @Test
    void 비밀번호가_짧으면_가입할_수_없다() {
        assertThrows(IllegalArgumentException.class, () -> userService.save(request("shortpw", "123")));
    }

    @Test
    void 같은_아이디로_두_번_가입할_수_없다() {
        userService.save(request("dup", "pass1234"));
        assertThrows(IllegalArgumentException.class, () -> userService.save(request("dup", "pass1234")));
    }
}
