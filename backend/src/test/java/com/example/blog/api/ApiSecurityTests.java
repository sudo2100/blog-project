package com.example.blog.api;

import com.example.blog.auth.jwt.JwtProvider;
import com.example.blog.user.User;
import com.example.blog.user.UserRepository;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/** 실제 HTTP 요청처럼 보내서 보안 설정과 상태 코드(401/400/404)를 확인한다. */
@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ApiSecurityTests {
    @Autowired MockMvc mvc;
    @Autowired JwtProvider jwtProvider;
    @Autowired UserRepository userRepository;

    private String bearer(String username, String role) {
        return "Bearer " + jwtProvider.createToken(UsernamePasswordAuthenticationToken.authenticated(
                username, null, List.of(new SimpleGrantedAuthority("ROLE_" + role))));
    }

    @Test
    void 회원_목록은_비로그인으로_볼_수_없다() throws Exception {
        mvc.perform(get("/api/users")).andExpect(status().isUnauthorized());
        mvc.perform(get("/api/admin/users")).andExpect(status().isUnauthorized());
    }

    @Test
    void 제목_없는_글은_400() throws Exception {
        mvc.perform(post("/api/posts").header("Authorization", bearer("kim", "USER"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"content\":\"내용\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.error").value("제목을 입력하세요."));
    }

    @Test
    void 없는_글은_404_JSON() throws Exception {
        mvc.perform(get("/api/posts/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error").value("글을 찾을 수 없습니다."));
    }

    @Test
    void 삭제된_회원의_토큰으로_me를_부르면_401() throws Exception {
        mvc.perform(get("/api/auth/me").header("Authorization", bearer("ghost", "USER")))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void 아이디가_너무_길면_가입_400() throws Exception {
        mvc.perform(post("/api/signup").contentType(MediaType.APPLICATION_JSON)
                        .content("{\"username\":\"" + "a".repeat(31) + "\",\"password\":\"pass1234\"}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void 남의_글_수정은_403_JSON() throws Exception {
        userRepository.save(User.builder().username("owner").password("x").role("USER").build());
        String body = mvc.perform(post("/api/posts").header("Authorization", bearer("owner", "USER"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"t\",\"content\":\"c\"}"))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();
        String id = body.replaceAll(".*\"id\":(\\d+).*", "$1");
        mvc.perform(put("/api/posts/" + id).header("Authorization", bearer("other", "USER"))
                        .contentType(MediaType.APPLICATION_JSON).content("{\"title\":\"x\",\"content\":\"y\"}"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error").value("작성자만 수정할 수 있습니다."));
    }
}
