package br.login.AppLogin.mapper;

import br.login.AppLogin.dto.request.RegisterRequestDTO;
import br.login.AppLogin.dto.response.UserResponseDTO;
import br.login.AppLogin.model.entity.User;
import org.springframework.stereotype.Component;

@Component
public class UserMapper {

    // Converte o DTO de cadastro em Entidade pronta para ir para o banco (já com a senha criptografada)
    public User toEntity(RegisterRequestDTO dto, String encodedPassword) {
        return User.builder()
                .name(dto.name())
                // Se vier string vazia "", salva como null no banco para não quebrar a constraint UNIQUE
                .email(dto.email() != null && !dto.email().isBlank() ? dto.email().trim() : null)
                .phoneNumber(dto.phoneNumber() != null && !dto.phoneNumber().isBlank() ? dto.phoneNumber().trim() : null)
                .password(encodedPassword)
                .role(dto.role())
                .build();
    }

    // Converte a Entidade do banco em DTO seguro para retornar na API
    public UserResponseDTO toResponse(User user) {
        return new UserResponseDTO(
                user.getId(),
                user.getName(),
                user.getEmail(),
                user.getPhoneNumber(),
                user.getRole()
        );
    }
}


