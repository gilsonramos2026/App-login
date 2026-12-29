package br.login.AppLogin.dto.request;

import br.login.AppLogin.model.enums.Role;
import jakarta.validation.constraints.*;

public record RegisterRequestDTO(

        @NotBlank(message = "O nome é obrigatório")
        String name,

        @Email(message = "Formato de e-mail inválido")
        String email,

        @Pattern(
                regexp = "^\\+?[1-9]\\d{1,14}$",
                message = "Celular inválido. Use o formato internacional (ex: +5511999999999)"
        )
        String phoneNumber,

        @NotBlank(message = "A senha é obrigatória")
        @Size(min = 6, message = "A senha deve ter no mínimo 6 caracteres")
        String password,

        @NotNull(message = "O papel (role) é obrigatório (USER ou ADMIN)")
        Role role

) {
    // Validação customizada: o Bean Validation executa métodos que começam com "is" e têm @AssertTrue.
    // Aqui garantimos que a pessoa preencheu o e-mail OU o celular.
    @AssertTrue(message = "É obrigatório informar pelo menos um e-mail ou número de celular")
    public boolean isContactProvided() {
        boolean hasEmail = email != null && !email.isBlank();
        boolean hasPhone = phoneNumber != null && !phoneNumber.isBlank();
        return hasEmail || hasPhone;
    }
}


