package br.login.AppLogin.service.impl;

import br.login.AppLogin.dto.request.DeleteAccountRequestDTO;
import br.login.AppLogin.dto.request.ForgotPasswordRequestDTO;
import br.login.AppLogin.dto.request.RegisterRequestDTO;
import br.login.AppLogin.dto.request.ResetPasswordRequestDTO;
import br.login.AppLogin.dto.response.UserResponseDTO;
import br.login.AppLogin.exception.BusinessException;
import br.login.AppLogin.mapper.UserMapper;
import br.login.AppLogin.model.entity.User;
import br.login.AppLogin.model.enums.Role;
import br.login.AppLogin.repository.UserRepository;
import br.login.AppLogin.security.TokenService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.time.LocalDateTime;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private UserRepository userRepository;

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private TokenService tokenService;

    @Mock
    private AuthenticationManager authenticationManager;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    @DisplayName("Deve cadastrar usuário com sucesso usando apenas número de celular")
    void shouldRegisterUserWithPhoneNumberOnly() {
        var request = new RegisterRequestDTO("Carlos", null, "+5516999998888", "123456", Role.USER);
        var userEntity = User.builder()
                .id(UUID.randomUUID())
                .name("Carlos")
                .phoneNumber("+5516999998888")
                .password("encodedPass")
                .role(Role.USER)
                .build();
        var expectedResponse = new UserResponseDTO(userEntity.getId(), "Carlos", null, "+5516999998888", Role.USER);

        when(userRepository.existsByPhoneNumber("+5516999998888")).thenReturn(false);
        when(passwordEncoder.encode("123456")).thenReturn("encodedPass");
        when(userMapper.toEntity(request, "encodedPass")).thenReturn(userEntity);
        when(userRepository.save(userEntity)).thenReturn(userEntity);
        when(userMapper.toResponse(userEntity)).thenReturn(expectedResponse);

        UserResponseDTO result = authService.register(request);

        assertNotNull(result);
        assertEquals("+5516999998888", result.phoneNumber());
        assertNull(result.email());
        verify(userRepository, times(1)).save(userEntity);
    }

    @Test
    @DisplayName("Deve lançar BusinessException quando o celular já estiver cadastrado")
    void shouldThrowExceptionWhenPhoneAlreadyExists() {
        var request = new RegisterRequestDTO("Carlos", null, "+5516999998888", "123456", Role.USER);

        when(userRepository.existsByPhoneNumber("+5516999998888")).thenReturn(true);

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.register(request));
        assertEquals("Este número de celular já está cadastrado.", ex.getMessage());
        verify(userRepository, never()).save(any());
    }

    @Test
    @DisplayName("Deve gerar código de recuperação de 6 dígitos para usuário válido")
    void shouldGenerateResetCodeForValidUser() {
        var user = User.builder()
                .id(UUID.randomUUID())
                .phoneNumber("+5516999998888")
                .build();

        when(userRepository.findByEmailOrPhoneNumber("+5516999998888")).thenReturn(Optional.of(user));

        String code = authService.forgotPassword(new ForgotPasswordRequestDTO("+5516999998888"));

        assertNotNull(code);
        assertEquals(6, code.length());
        assertNotNull(user.getResetTokenExpiresAt());
        verify(userRepository).save(user);
    }

    @Test
    @DisplayName("Deve lançar erro ao tentar redefinir senha com código expirado")
    void shouldThrowExceptionWhenResetTokenIsExpired() {
        var user = User.builder()
                .resetToken("123456")
                .resetTokenExpiresAt(LocalDateTime.now().minusMinutes(5)) // Expirado há 5 min
                .build();

        when(userRepository.findByResetToken("123456")).thenReturn(Optional.of(user));

        var request = new ResetPasswordRequestDTO("123456", "novaSenha123");

        BusinessException ex = assertThrows(BusinessException.class, () -> authService.resetPassword(request));
        assertEquals("O código de recuperação expirou. Solicite um novo.", ex.getMessage());
    }

    @Test
    @DisplayName("Deve bloquear exclusão de conta se a senha atual estiver incorreta")
    void shouldNotDeleteAccountWhenPasswordIsWrong() {
        UUID userId = UUID.randomUUID();
        var user = User.builder().id(userId).password("encodedPass").build();

        when(userRepository.findById(userId)).thenReturn(Optional.of(user));
        when(passwordEncoder.matches("senhaErrada", "encodedPass")).thenReturn(false);

        var request = new DeleteAccountRequestDTO("senhaErrada");

        assertThrows(BusinessException.class, () -> authService.deleteMyAccount(userId, request));
        verify(userRepository, never()).delete(any());
    }
}
