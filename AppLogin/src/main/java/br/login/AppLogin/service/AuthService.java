package br.login.AppLogin.service;

import br.login.AppLogin.dto.request.*;
import br.login.AppLogin.dto.response.AuthResponseDTO;
import br.login.AppLogin.dto.response.UserResponseDTO;

import java.util.List;
import java.util.UUID;

public interface AuthService {
    // Create & Login
    UserResponseDTO register(RegisterRequestDTO request);
    AuthResponseDTO login(LoginRequestDTO request);

    // Read
    UserResponseDTO getMyProfile(UUID userId);
    List<UserResponseDTO> findAllUsers(); // Exclusivo ADMIN

    // Update & Recuperação de Senha
    UserResponseDTO updateProfile(UUID userId, UpdateProfileRequestDTO request);
    String forgotPassword(ForgotPasswordRequestDTO request);
    void resetPassword(ResetPasswordRequestDTO request);

    // Delete
    void deleteMyAccount(UUID userId, DeleteAccountRequestDTO request);
    void deleteUserById(UUID targetUserId); // Exclusivo ADMIN
}


