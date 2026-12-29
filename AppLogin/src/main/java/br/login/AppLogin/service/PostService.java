package br.login.AppLogin.service;

import br.login.AppLogin.dto.request.PostRequestDTO;
import br.login.AppLogin.dto.response.PostResponseDTO;

import java.util.List;
import java.util.UUID;

public interface PostService {
    List<PostResponseDTO> findAll();
    PostResponseDTO findById(UUID id);
    PostResponseDTO create(PostRequestDTO request);
    PostResponseDTO update(UUID id, PostRequestDTO request);
    void delete(UUID id);
}

