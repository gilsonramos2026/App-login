import { useState, useEffect } from 'react';
import { useAuth } from '../hooks/useAuth';
import { authService } from '../services/authService';

export function ProfilePage() {
  const { user, isAdmin, refreshProfile, logout } = useAuth();

  // Estado de edição de perfil
  const [name, setName] = useState(user?.name || '');
  const [email, setEmail] = useState(user?.email || '');
  const [phoneNumber, setPhoneNumber] = useState(user?.phoneNumber || '');
  const [message, setMessage] = useState('');
  const [error, setError] = useState('');

  // Estado de exclusão da própria conta
  const [deletePassword, setDeletePassword] = useState('');

  // Lista de usuários (exclusivo ADMIN)
  const [usersList, setUsersList] = useState([]);

  const loadAllUsers = async () => {
    if (!isAdmin) return;
    try {
      const data = await authService.getAllUsers();
      setUsersList(data);
    } catch (err) {
      setError(err.message);
    }
  };

  useEffect(() => {
    loadAllUsers();
  }, [isAdmin]);

  const handleUpdateProfile = async (e) => {
    e.preventDefault();
    setMessage('');
    setError('');
    try {
      await authService.updateProfile({
        name,
        email: email || null,
        phoneNumber: phoneNumber || null,
      });
      await refreshProfile();
      setMessage('Perfil atualizado com sucesso!');
    } catch (err) {
      setError(err.message);
    }
  };

  const handleDeleteMyAccount = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await authService.deleteMyAccount(deletePassword);
      logout(); // Desloga imediatamente após apagar a conta
    } catch (err) {
      setError(err.message);
    }
  };

  const handleAdminDeleteUser = async (targetId) => {
    try {
      await authService.deleteUserById(targetId);
      loadAllUsers();
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="max-w-4xl mx-auto px-4 py-8 space-y-8">
      {message && <div className="p-3 bg-green-100 text-green-700 rounded text-sm">{message}</div>}
      {error && <div className="p-3 bg-red-100 text-red-700 rounded text-sm">{error}</div>}

      {/* 1. Editar Meus Dados */}
      <section className="bg-white p-6 rounded-xl shadow-sm border border-slate-200">
        <h2 className="text-lg font-bold text-slate-800 mb-4">Meus Dados</h2>
        <form onSubmit={handleUpdateProfile} className="space-y-4">
          <div>
            <label className="block text-sm font-medium text-slate-700">Nome</label>
            <input
              type="text"
              required
              value={name}
              onChange={(e) => setName(e.target.value)}
              className="mt-1 w-full border border-slate-300 rounded-lg px-3 py-2"
            />
          </div>
          <div className="grid grid-cols-1 sm:grid-cols-2 gap-4">
            <div>
              <label className="block text-sm font-medium text-slate-700">E-mail</label>
              <input
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="mt-1 w-full border border-slate-300 rounded-lg px-3 py-2"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700">Celular</label>
              <input
                type="text"
                value={phoneNumber}
                onChange={(e) => setPhoneNumber(e.target.value)}
                className="mt-1 w-full border border-slate-300 rounded-lg px-3 py-2"
              />
            </div>
          </div>
          <button
            type="submit"
            className="bg-slate-900 hover:bg-slate-800 text-white font-semibold px-5 py-2 rounded-lg transition cursor-pointer"
          >
            Salvar Alterações
          </button>
        </form>
      </section>

      {/* 2. Painel de Gestão de Usuários (Visível apenas para ADMIN) */}
      {isAdmin && (
        <section className="bg-white p-6 rounded-xl shadow-sm border border-amber-300">
          <h2 className="text-lg font-bold text-slate-800 mb-4">
            [ADMIN] Usuários Cadastrados no Sistema
          </h2>
          <div className="divide-y divide-slate-200">
            {usersList.map((u) => (
              <div key={u.id} className="py-3 flex justify-between items-center text-sm">
                <div>
                  <span className="font-bold text-slate-900">{u.name}</span>{' '}
                  <span className="text-xs px-2 py-0.5 rounded bg-slate-100 font-medium">
                    {u.role}
                  </span>
                  <p className="text-slate-500">
                    {u.email || 'Sem e-mail'} • {u.phoneNumber || 'Sem celular'}
                  </p>
                </div>

                {u.id !== user.id && (
                  <button
                    onClick={() => handleAdminDeleteUser(u.id)}
                    className="bg-red-100 hover:bg-red-200 text-red-700 font-semibold px-3 py-1 rounded text-xs cursor-pointer"
                  >
                    Remover Usuário
                  </button>
                )}
              </div>
            ))}
          </div>
        </section>
      )}

      {/* 3. Zona de Perigo: Excluir Própria Conta */}
      <section className="bg-red-50 p-6 rounded-xl border border-red-200">
        <h2 className="text-lg font-bold text-red-800 mb-2">Excluir Minha Conta</h2>
        <p className="text-sm text-red-700 mb-4">
          Esta ação é permanente. Digite sua senha atual para confirmar.
        </p>
        <form onSubmit={handleDeleteMyAccount} className="flex flex-col sm:flex-row gap-3">
          <input
            type="password"
            required
            placeholder="Sua senha atual"
            value={deletePassword}
            onChange={(e) => setDeletePassword(e.target.value)}
            className="border border-red-300 bg-white rounded-lg px-3 py-2 text-sm flex-1"
          />
          <button
            type="submit"
            className="bg-red-600 hover:bg-red-700 text-white font-semibold px-5 py-2 rounded-lg text-sm transition cursor-pointer"
          >
            Excluir Conta Definitivamente
          </button>
        </form>
      </section>
    </div>
  );
}
