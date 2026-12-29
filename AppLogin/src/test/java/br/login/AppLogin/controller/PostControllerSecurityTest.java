package br.login.AppLogin.controller;

import br.login.AppLogin.dto.request.PostRequestDTO;
import br.login.AppLogin.dto.response.PostResponseDTO;
import br.login.AppLogin.repository.UserRepository;
import br.login.AppLogin.security.SecurityConfig;
import br.login.AppLogin.security.SecurityFilter;
import br.login.AppLogin.security.TokenService;
import br.login.AppLogin.service.PostService;
import com.fasterxml.jackson.databind.ObjectMapper;
import jakarta.servlet.FilterChain;
import jakarta.servlet.ServletRequest;
import jakarta.servlet.ServletResponse;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.doAnswer;
import static org.mockito.Mockito.when;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PostController.class)
@Import(SecurityConfig.class)
class PostControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    private final ObjectMapper objectMapper = new ObjectMapper();

    @MockitoBean
    private PostService postService;

    @MockitoBean
    private SecurityFilter securityFilter;

    @MockitoBean
    private TokenService tokenService;

    @MockitoBean
    private UserRepository userRepository;

    @BeforeEach
    void setupFilter() throws Exception {
        doAnswer(invocation -> {
            ServletRequest req = invocation.getArgument(0);
            ServletResponse res = invocation.getArgument(1);
            FilterChain chain = invocation.getArgument(2);
            chain.doFilter(req, res);
            return null;
        }).when(securityFilter).doFilter(any(), any(), any());
    }

    @Test
    @DisplayName("USER deve conseguir listar posts (200 OK)")
    void userShouldReadPosts() throws Exception {
        when(postService.findAll()).thenReturn(List.of());

        mockMvc.perform(get("/api/posts")
                        .with(user("leitor").roles("USER")))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("USER NÃO deve conseguir criar post (403 Forbidden)")
    void userShouldNotCreatePost() throws Exception {
        var request = new PostRequestDTO("Título Teste", "Conteúdo Teste");

        mockMvc.perform(post("/api/posts")
                        .with(user("leitor").roles("USER"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("ADMIN deve conseguir criar post (201 Created)")
    void adminShouldCreatePost() throws Exception {
        var request = new PostRequestDTO("Título Admin", "Conteúdo Admin");
        var response = new PostResponseDTO(UUID.randomUUID(), "Título Admin", "Conteúdo Admin", LocalDateTime.now(), LocalDateTime.now());

        when(postService.create(any())).thenReturn(response);

        mockMvc.perform(post("/api/posts")
                        .with(user("admin").roles("ADMIN"))
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated());
    }

    @Test
    @DisplayName("USER NÃO deve conseguir deletar post (403 Forbidden)")
    void userShouldNotDeletePost() throws Exception {
        UUID postId = UUID.randomUUID();

        mockMvc.perform(delete("/api/posts/" + postId)
                        .with(user("leitor").roles("USER")))
                .andExpect(status().isForbidden());
    }

    @Test
    @DisplayName("ADMIN deve conseguir deletar post (204 No Content)")
    void adminShouldDeletePost() throws Exception {
        UUID postId = UUID.randomUUID();

        mockMvc.perform(delete("/api/posts/" + postId)
                        .with(user("admin").roles("ADMIN")))
                .andExpect(status().isNoContent());
    }
}
