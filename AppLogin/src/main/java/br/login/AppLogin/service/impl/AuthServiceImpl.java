package br.login.AppLogin.service.impl;

import br.login.AppLogin.dto.request.*;
import br.login.AppLogin.dto.response.AuthResponseDTO;
import br.login.AppLogin.dto.response.UserResponseDTO;
import br.login.AppLogin.exception.BusinessException;
import br.login.AppLogin.mapper.UserMapper;
import br.login.AppLogin.model.entity.User;
import br.login.AppLogin.repository.UserRepository;
import br.login.AppLogin.security.TokenService;
import br.login.AppLogin.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.security.SecureRandom;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final TokenService tokenService;
    private final AuthenticationManager authenticationManager;

    @Override
    @Transactional
    public UserResponseDTO register(RegisterRequestDTO request) {
        if (request.email() != null && !request.email().isBlank()
                && userRepository.existsByEmail(request.email().trim())) {
            throw new BusinessException("Este e-mail já está cadastrado.");
        }

        if (request.phoneNumber() != null && !request.phoneNumber().isBlank()
                && userRepository.existsByPhoneNumber(request.phoneNumber().trim())) {
            throw new BusinessException("Este número de celular já está cadastrado.");
        }

        String encodedPassword = passwordEncoder.encode(request.password());
        User newUser = userMapper.toEntity(request, encodedPassword);
        return userMapper.toResponse(userRepository.save(newUser));
    }

    @Override
    public AuthResponseDTO login(LoginRequestDTO request) {
        var credentials = new UsernamePasswordAuthenticationToken(
                request.identifier().trim(),
                request.password()
        );
        var authentication = authenticationManager.authenticate(credentials);
        User authenticatedUser = (User) authentication.getPrincipal();
        String token = tokenService.generateToken(authenticatedUser);

        return new AuthResponseDTO(token, "Bearer", userMapper.toResponse(authenticatedUser));
    }

    @Override
    @Transactional(readOnly = true)
    public UserResponseDTO getMyProfile(UUID userId) {
        User user = findUserOrThrow(userId);
        return userMapper.toResponse(user);
    }

    @Override
    @Transactional(readOnly = true)
    public List<UserResponseDTO> findAllUsers() {
        return userRepository.findAll().stream()
                .map(userMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional
    public UserResponseDTO updateProfile(UUID userId, UpdateProfileRequestDTO request) {
        User user = findUserOrThrow(userId);

        String newEmail = (request.email() != null && !request.email().isBlank()) ? request.email().trim() : null;
        String newPhone = (request.phoneNumber() != null && !request.phoneNumber().isBlank()) ? request.phoneNumber().trim() : null;

        // Valida se o novo e-mail já pertence a OUTRO usuário
        if (newEmail != null && !newEmail.equals(user.getEmail()) && userRepository.existsByEmail(newEmail)) {
            throw new BusinessException("Este e-mail já está em uso por outra conta.");
        }

        // Valida se o novo celular já pertence a OUTRO usuário
        if (newPhone != null && !newPhone.equals(user.getPhoneNumber()) && userRepository.existsByPhoneNumber(newPhone)) {
            throw new BusinessException("Este número de celular já está em uso por outra conta.");
        }

        user.setName(request.name().trim());
        user.setEmail(newEmail);
        user.setPhoneNumber(newPhone);

        return userMapper.toResponse(userRepository.save(user));
    }

    @Override
    @Transactional
    public String forgotPassword(ForgotPasswordRequestDTO request) {
        User user = userRepository.findByEmailOrPhoneNumber(request.identifier().trim())
                .orElseThrow(() -> new BusinessException("Nenhuma conta encontrada com este e-mail ou celular."));

        // Gera um código numérico de 6 dígitos (fácil de enviar por SMS ou E-mail)
        String resetCode = String.format("%06d", new SecureRandom().nextInt(999999));

        user.setResetToken(resetCode);
        user.setResetTokenExpiresAt(LocalDateTime.now().plusMinutes(15)); // Válido por 15 minutos
        userRepository.save(user);

        // NOTA: Em produção, aqui você chamaria um EmailService ou SmsService (Twilio/AWS SNS)
        // para enviar o 'resetCode'. Por enquanto, retornamos o código para você testar no Swagger.
        return resetCode;
    }

    @Override
    @Transactional
    public void resetPassword(ResetPasswordRequestDTO request) {
        User user = userRepository.findByResetToken(request.token().trim())
                .orElseThrow(() -> new BusinessException("Código de recuperação inválido."));

        if (user.getResetTokenExpiresAt() == null || user.getResetTokenExpiresAt().isBefore(LocalDateTime.now())) {
            throw new BusinessException("O código de recuperação expirou. Solicite um novo.");
        }

        // Atualiza a senha criptografada e limpa o token usado
        user.setPassword(passwordEncoder.encode(request.newPassword()));
        user.setResetToken(null);
        user.setResetTokenExpiresAt(null);

        userRepository.save(user);
    }

    @Override
    @Transactional
    public void deleteMyAccount(UUID userId, DeleteAccountRequestDTO request) {
        User user = findUserOrThrow(userId);

        // Confirma se a senha digitada bate com a senha do banco antes de apagar a conta
        if (!passwordEncoder.matches(request.currentPassword(), user.getPassword())) {
            throw new BusinessException("Senha atual incorreta. Não foi possível excluir a conta.");
        }

        userRepository.delete(user);
    }

    @Override
    @Transactional
    public void deleteUserById(UUID targetUserId) {
        if (!userRepository.existsById(targetUserId)) {
            throw new BusinessException("Usuário não encontrado.");
        }
        userRepository.deleteById(targetUserId);
    }

    private User findUserOrThrow(UUID id) {
        return userRepository.findById(id)
                .orElseThrow(() -> new BusinessException("Usuário não encontrado."));
    }
}

