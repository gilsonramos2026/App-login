import { apiFetch } from './api';

export const authService = {
  // Autenticação e Cadastro
  login: (identifier, password) =>
    apiFetch('/auth/login', {
      method: 'POST',
      body: JSON.stringify({ identifier, password }),
    }),

  register: (userData) =>
    apiFetch('/auth/register', {
      method: 'POST',
      body: JSON.stringify(userData),
    }),

  // Recuperação de Senha
  forgotPassword: (identifier) =>
    apiFetch('/auth/forgot-password', {
      method: 'POST',
      body: JSON.stringify({ identifier }),
    }),

  resetPassword: (token, newPassword) =>
    apiFetch('/auth/reset-password', {
      method: 'POST',
      body: JSON.stringify({ token, newPassword }),
    }),

  // Perfil do Usuário Logado
  getProfile: () => apiFetch('/auth/me'),

  updateProfile: (profileData) =>
    apiFetch('/auth/me', {
      method: 'PUT',
      body: JSON.stringify(profileData),
    }),

  deleteMyAccount: (currentPassword) =>
    apiFetch('/auth/me', {
      method: 'DELETE',
      body: JSON.stringify({ currentPassword }),
    }),

  // Exclusivo ADMIN
  getAllUsers: () => apiFetch('/auth/users'),

  deleteUserById: (id) =>
    apiFetch(`/auth/users/${id}`, {
      method: 'DELETE',
    }),
};
