package br.login.AppLogin.dto.request;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;

public record UpdateProfileRequestDTO(
        @NotBlank(message = "O nome é obrigatório")
        String name,

        @Email(message = "Formato de e-mail inválido")
        String email,

        @Pattern(regexp = "^\\+?[1-9]\\d{1,14}$", message = "Celular inválido (ex: +5511999999999)")
        String phoneNumber
) {
    @AssertTrue(message = "É obrigatório manter ao menos um e-mail ou número de celular")
    public boolean isContactProvided() {
        return (email != null && !email.isBlank()) || (phoneNumber != null && !phoneNumber.isBlank());
    }
}
