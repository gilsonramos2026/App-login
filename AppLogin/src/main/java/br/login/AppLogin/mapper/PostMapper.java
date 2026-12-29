package br.login.AppLogin.mapper;

import br.login.AppLogin.dto.request.PostRequestDTO;
import br.login.AppLogin.dto.response.PostResponseDTO;
import br.login.AppLogin.model.entity.Post;
import org.springframework.stereotype.Component;

@Component
public class PostMapper {

    public Post toEntity(PostRequestDTO dto) {
        return Post.builder()
                .title(dto.title().trim())
                .content(dto.content().trim())
                .build();
    }

    public PostResponseDTO toResponse(Post post) {
        return new PostResponseDTO(
                post.getId(),
                post.getTitle(),
                post.getContent(),
                post.getCreatedAt(),
                post.getUpdatedAt()
        );
    }
}

