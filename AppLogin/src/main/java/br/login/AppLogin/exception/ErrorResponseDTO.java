package br.login.AppLogin.exception;

import java.time.LocalDateTime;
import java.util.Map;

public record ErrorResponseDTO(
        LocalDateTime timestamp,
        int status,
        String error,
        String message,
        Map<String, String> fieldErrors // Preenchido apenas quando houver erro de validação nos campos
) {
    // Construtor simplificado para erros gerais (sem lista de campos)
    public ErrorResponseDTO(int status, String error, String message) {
        this(LocalDateTime.now(), status, error, message, null);
    }
}

