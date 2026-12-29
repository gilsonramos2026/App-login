package br.login.AppLogin.service.impl;

import br.login.AppLogin.dto.request.PostRequestDTO;
import br.login.AppLogin.dto.response.PostResponseDTO;
import br.login.AppLogin.exception.BusinessException;
import br.login.AppLogin.mapper.PostMapper;
import br.login.AppLogin.model.entity.Post;
import br.login.AppLogin.repository.PostRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class PostServiceImplTest {

    @Mock
    private PostRepository postRepository;

    @Mock
    private PostMapper postMapper;

    @InjectMocks
    private PostServiceImpl postService;

    @Test
    @DisplayName("Deve atualizar um post existente com sucesso")
    void shouldUpdateExistingPost() {
        UUID id = UUID.randomUUID();
        Post existingPost = Post.builder().id(id).title("Antigo").content("Texto antigo").build();
        PostRequestDTO request = new PostRequestDTO("Novo Título", "Novo Texto");
        PostResponseDTO expectedResponse = new PostResponseDTO(id, "Novo Título", "Novo Texto", LocalDateTime.now(), LocalDateTime.now());

        when(postRepository.findById(id)).thenReturn(Optional.of(existingPost));
        when(postRepository.save(existingPost)).thenReturn(existingPost);
        when(postMapper.toResponse(existingPost)).thenReturn(expectedResponse);

        PostResponseDTO result = postService.update(id, request);

        assertEquals("Novo Título", result.title());
        assertEquals("Novo Texto", result.content());
        verify(postRepository).save(existingPost);
    }

    @Test
    @DisplayName("Deve lançar BusinessException ao tentar deletar post inexistente")
    void shouldThrowExceptionWhenDeletingNonExistentPost() {
        UUID id = UUID.randomUUID();
        when(postRepository.existsById(id)).thenReturn(false);

        assertThrows(BusinessException.class, () -> postService.delete(id));
        verify(postRepository, never()).deleteById(any());
    }
}
