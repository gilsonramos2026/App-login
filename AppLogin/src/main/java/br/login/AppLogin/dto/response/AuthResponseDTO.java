package br.login.AppLogin.dto.response;

public record AuthResponseDTO(
        String token,
        String type,          // Geralmente "Bearer"
        UserResponseDTO user  // Dados básicos do usuário logado
) {}


