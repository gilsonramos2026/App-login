package br.login.AppLogin.dto.request;

import jakarta.validation.constraints.NotBlank;

public record DeleteAccountRequestDTO(
        @NotBlank(message = "Confirme sua senha atual para excluir a conta")
        String currentPassword
) {}

