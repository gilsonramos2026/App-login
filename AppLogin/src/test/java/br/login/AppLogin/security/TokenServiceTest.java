package br.login.AppLogin.security;

import br.login.AppLogin.model.entity.User;
import br.login.AppLogin.model.enums.Role;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class TokenServiceTest {

    private TokenService tokenService;

    @BeforeEach
    void setUp() {
        tokenService = new TokenService();
        // Injeta a chave secreta que normalmente vem do application.yml
        ReflectionTestUtils.setField(tokenService, "secret", "chave-secreta-de-teste-123");
    }

    @Test
    @DisplayName("Deve gerar um token JWT válido e extrair o celular do usuário")
    void shouldGenerateAndValidateTokenWithPhoneNumber() {
        User user = User.builder()
                .id(UUID.randomUUID())
                .name("Admin Celular")
                .phoneNumber("+5516999998888")
                .role(Role.ADMIN)
                .build();

        String token = tokenService.generateToken(user);
        assertNotNull(token);
        assertFalse(token.isBlank());

        String subject = tokenService.validateToken(token);
        assertEquals("+5516999998888", subject);
    }

    @Test
    @DisplayName("Deve retornar vazio quando o token for inválido ou adulterado")
    void shouldReturnEmptyWhenTokenIsInvalid() {
        String invalidToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.tokenFalso.assinaturaInvalida";

        String subject = tokenService.validateToken(invalidToken);
        assertEquals("", subject);
    }
}
