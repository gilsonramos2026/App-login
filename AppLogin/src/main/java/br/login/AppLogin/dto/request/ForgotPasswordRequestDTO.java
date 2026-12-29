package br.login.AppLogin.dto.request;

import jakarta.validation.constraints.NotBlank;

public record ForgotPasswordRequestDTO(
        @NotBlank(message = "Informe o e-mail ou número de celular cadastrado")
        String identifier
) {}

