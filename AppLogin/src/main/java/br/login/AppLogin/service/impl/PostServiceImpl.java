package br.login.AppLogin.service.impl;

import br.login.AppLogin.dto.request.PostRequestDTO;
import br.login.AppLogin.dto.response.PostResponseDTO;
import br.login.AppLogin.exception.BusinessException;
import br.login.AppLogin.mapper.PostMapper;
import br.login.AppLogin.model.entity.Post;
import br.login.AppLogin.repository.PostRepository;
import br.login.AppLogin.service.PostService;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class PostServiceImpl implements PostService {

    private final PostRepository postRepository;
    private final PostMapper postMapper;

    @Override
    @Transactional(readOnly = true)
    public List<PostResponseDTO> findAll() {
        return postRepository.findAll()
                .stream()
                .map(postMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public PostResponseDTO findById(UUID id) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Conteúdo não encontrado com o ID informado."));
        return postMapper.toResponse(post);
    }

    @Override
    @Transactional
    public PostResponseDTO create(PostRequestDTO request) {
        Post post = postMapper.toEntity(request);
        return postMapper.toResponse(postRepository.save(post));
    }

    @Override
    @Transactional
    public PostResponseDTO update(UUID id, PostRequestDTO request) {
        Post post = postRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Conteúdo não encontrado com o ID informado."));

        post.setTitle(request.title().trim());
        post.setContent(request.content().trim());

        return postMapper.toResponse(postRepository.save(post));
    }

    @Override
    @Transactional
    public void delete(UUID id) {
        if (!postRepository.existsById(id)) {
            throw new BusinessException("Conteúdo não encontrado com o ID informado.");
        }
        postRepository.deleteById(id);
    }
}

