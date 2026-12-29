package br.login.AppLogin.controller;

import br.login.AppLogin.dto.request.*;
import br.login.AppLogin.dto.response.AuthResponseDTO;
import br.login.AppLogin.dto.response.UserResponseDTO;
import br.login.AppLogin.model.entity.User;
import br.login.AppLogin.service.AuthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/auth")
@RequiredArgsConstructor
@Tag(name = "1. Autenticação e Usuários", description = "Cadastro, Login, Recuperação de Senha e Gestão de Conta")
public class AuthController {

    private final AuthService authService;

    // --- ROTAS PÚBLICAS ---

    @PostMapping("/register")
    @Operation(summary = "Cadastrar novo usuário (via e-mail, celular ou ambos)")
    public ResponseEntity<UserResponseDTO> register(@RequestBody @Valid RegisterRequestDTO request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(authService.register(request));
    }

    @PostMapping("/login")
    @Operation(summary = "Realizar login com e-mail ou celular e obter Token JWT")
    public ResponseEntity<AuthResponseDTO> login(@RequestBody @Valid LoginRequestDTO request) {
        return ResponseEntity.ok(authService.login(request));
    }

    @PostMapping("/forgot-password")
    @Operation(summary = "Solicitar código de recuperação de senha")
    public ResponseEntity<Map<String, String>> forgotPassword(@RequestBody @Valid ForgotPasswordRequestDTO request) {
        String code = authService.forgotPassword(request);
        return ResponseEntity.ok(Map.of(
                "message", "Código de recuperação gerado com sucesso (válido por 15 min).",
                "resetCode", code // Exibido aqui apenas para facilitar seus testes no Swagger
        ));
    }

    @PostMapping("/reset-password")
    @Operation(summary = "Redefinir senha usando o código recebido")
    public ResponseEntity<Map<String, String>> resetPassword(@RequestBody @Valid ResetPasswordRequestDTO request) {
        authService.resetPassword(request);
        return ResponseEntity.ok(Map.of("message", "Senha redefinida com sucesso!"));
    }

    // --- ROTAS DO PRÓPRIO USUÁRIO LOGADO (USER ou ADMIN) ---

    @GetMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Visualizar dados do meu perfil")
    public ResponseEntity<UserResponseDTO> getMyProfile(@AuthenticationPrincipal User loggedUser) {
        return ResponseEntity.ok(authService.getMyProfile(loggedUser.getId()));
    }

    @PutMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Atualizar dados do meu perfil")
    public ResponseEntity<UserResponseDTO> updateProfile(
            @AuthenticationPrincipal User loggedUser,
            @RequestBody @Valid UpdateProfileRequestDTO request) {
        return ResponseEntity.ok(authService.updateProfile(loggedUser.getId(), request));
    }

    @DeleteMapping("/me")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "Excluir minha própria conta (exige senha atual)")
    public ResponseEntity<Void> deleteMyAccount(
            @AuthenticationPrincipal User loggedUser,
            @RequestBody @Valid DeleteAccountRequestDTO request) {
        authService.deleteMyAccount(loggedUser.getId(), request);
        return ResponseEntity.noContent().build();
    }

    // --- ROTAS ADMINISTRATIVAS (Exclusivas ADMIN) ---

    @GetMapping("/users")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "[ADMIN] Listar todos os usuários cadastrados")
    public ResponseEntity<List<UserResponseDTO>> findAllUsers() {
        return ResponseEntity.ok(authService.findAllUsers());
    }

    @DeleteMapping("/users/{id}")
    @SecurityRequirement(name = "bearerAuth")
    @Operation(summary = "[ADMIN] Excluir um usuário pelo ID")
    public ResponseEntity<Void> deleteUserById(@PathVariable UUID id) {
        authService.deleteUserById(id);
        return ResponseEntity.noContent().build();
    }
}

