package br.login.AppLogin.dto.request;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(

        @NotBlank(message = "Informe o e-mail ou número de celular")
        String identifier, // Aceita tanto o e-mail quanto o telefone digitado

        @NotBlank(message = "A senha é obrigatória")
        String password

) {}

