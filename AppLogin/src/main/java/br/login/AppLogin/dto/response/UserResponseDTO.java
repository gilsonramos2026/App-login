package br.login.AppLogin.dto.response;

import br.login.AppLogin.model.enums.Role;

import java.util.UUID;

public record UserResponseDTO(
        UUID id,
        String name,
        String email,
        String phoneNumber,
        Role role
) {}


