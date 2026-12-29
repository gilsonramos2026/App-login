import { useState } from 'react';
import { useAuth } from '../hooks/useAuth';
import { authService } from '../services/authService';

export function LoginPage() {
  const { login } = useAuth();
  // Modos: 'login' | 'register' | 'forgot' | 'reset'
  const [mode, setMode] = useState('login');
  const [error, setError] = useState('');
  const [success, setSuccess] = useState('');

  // Campos gerais
  const [identifier, setIdentifier] = useState('');
  const [name, setName] = useState('');
  const [email, setEmail] = useState('');
  const [phoneNumber, setPhoneNumber] = useState('');
  const [password, setPassword] = useState('');
  const [role, setRole] = useState('USER');

  // Campos de recuperação
  const [resetCode, setResetCode] = useState('');
  const [newPassword, setNewPassword] = useState('');

  const switchMode = (newMode) => {
    setMode(newMode);
    setError('');
    setSuccess('');
  };

  const handleSubmit = async (e) => {
    e.preventDefault();
    setError('');
    setSuccess('');

    try {
      if (mode === 'login') {
        await login(identifier, password);
      } else if (mode === 'register') {
        await authService.register({
          name,
          email: email || null,
          phoneNumber: phoneNumber || null,
          password,
          role,
        });
        setSuccess('Conta criada com sucesso! Faça login abaixo.');
        setMode('login');
      } else if (mode === 'forgot') {
        const res = await authService.forgotPassword(identifier);
        setSuccess(`Código gerado: ${res.resetCode} (copie e cole abaixo)`);
        setMode('reset');
      } else if (mode === 'reset') {
        await authService.resetPassword(resetCode, newPassword);
        setSuccess('Senha alterada com sucesso! Faça login com a nova senha.');
        setResetCode('');
        setNewPassword('');
        setMode('login');
      }
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="max-w-md mx-auto my-12 bg-white p-8 rounded-xl shadow-md border border-slate-200">
      <h2 className="text-2xl font-bold text-slate-800 mb-6 text-center">
        {mode === 'login' && 'Acessar Sistema'}
        {mode === 'register' && 'Criar Nova Conta'}
        {mode === 'forgot' && 'Recuperar Senha'}
        {mode === 'reset' && 'Definir Nova Senha'}
      </h2>

      {error && <div className="mb-4 p-3 bg-red-100 text-red-700 rounded text-sm">{error}</div>}
      {success && <div className="mb-4 p-3 bg-green-100 text-green-700 rounded text-sm">{success}</div>}

      <form onSubmit={handleSubmit} className="space-y-4">
        {mode === 'login' && (
          <>
            <div>
              <label className="block text-sm font-medium text-slate-700">E-mail ou Celular</label>
              <input
                type="text"
                required
                value={identifier}
                onChange={(e) => setIdentifier(e.target.value)}
                placeholder="+5516999998888 ou email@teste.com"
                className="mt-1 w-full border border-slate-300 rounded-lg px-3 py-2"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700">Senha</label>
              <input
                type="password"
                required
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                className="mt-1 w-full border border-slate-300 rounded-lg px-3 py-2"
              />
            </div>
          </>
        )}

        {mode === 'register' && (
          <>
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
            <div>
              <label className="block text-sm font-medium text-slate-700">Celular (ex: +5516999998888)</label>
              <input
                type="text"
                value={phoneNumber}
                onChange={(e) => setPhoneNumber(e.target.value)}
                placeholder="+5516999998888"
                className="mt-1 w-full border border-slate-300 rounded-lg px-3 py-2"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700">E-mail (opcional se pôr celular)</label>
              <input
                type="email"
                value={email}
                onChange={(e) => setEmail(e.target.value)}
                className="mt-1 w-full border border-slate-300 rounded-lg px-3 py-2"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700">Senha (mín. 6 caracteres)</label>
              <input
                type="password"
                required
                value={password}
                onChange={(e) => setPassword(e.target.value)}
                className="mt-1 w-full border border-slate-300 rounded-lg px-3 py-2"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700">Papel de Acesso</label>
              <select
                value={role}
                onChange={(e) => setRole(e.target.value)}
                className="mt-1 w-full border border-slate-300 rounded-lg px-3 py-2 bg-white"
              >
                <option value="USER">USER (Apenas Visualiza)</option>
                <option value="ADMIN">ADMIN (Cria e Edita)</option>
              </select>
            </div>
          </>
        )}

        {mode === 'forgot' && (
          <div>
            <label className="block text-sm font-medium text-slate-700">
              Informe seu E-mail ou Celular cadastrado
            </label>
            <input
              type="text"
              required
              value={identifier}
              onChange={(e) => setIdentifier(e.target.value)}
              placeholder="+5516999998888 ou email@teste.com"
              className="mt-1 w-full border border-slate-300 rounded-lg px-3 py-2"
            />
          </div>
        )}

        {mode === 'reset' && (
          <>
            <div>
              <label className="block text-sm font-medium text-slate-700">Código de 6 dígitos</label>
              <input
                type="text"
                required
                value={resetCode}
                onChange={(e) => setResetCode(e.target.value)}
                placeholder="Ex: 482910"
                className="mt-1 w-full border border-slate-300 rounded-lg px-3 py-2"
              />
            </div>
            <div>
              <label className="block text-sm font-medium text-slate-700">Nova Senha</label>
              <input
                type="password"
                required
                value={newPassword}
                onChange={(e) => setNewPassword(e.target.value)}
                className="mt-1 w-full border border-slate-300 rounded-lg px-3 py-2"
              />
            </div>
          </>
        )}

        <button
          type="submit"
          className="w-full bg-slate-900 hover:bg-slate-800 text-white font-semibold py-2.5 rounded-lg transition cursor-pointer"
        >
          {mode === 'login' && 'Entrar'}
          {mode === 'register' && 'Cadastrar'}
          {mode === 'forgot' && 'Enviar Código'}
          {mode === 'reset' && 'Salvar Nova Senha'}
        </button>
      </form>

      <div className="mt-5 text-center text-sm text-slate-600 space-y-2">
        {mode === 'login' && (
          <>
            <p>
              <button
                type="button"
                onClick={() => switchMode('forgot')}
                className="text-slate-500 hover:text-slate-800 underline cursor-pointer"
              >
                Esqueci minha senha
              </button>
            </p>
            <p>
              Não tem conta?{' '}
              <button
                type="button"
                onClick={() => switchMode('register')}
                className="text-sky-600 font-semibold hover:underline cursor-pointer"
              >
                Cadastre-se
              </button>
            </p>
          </>
        )}

        {mode !== 'login' && (
          <p>
            <button
              type="button"
              onClick={() => switchMode('login')}
              className="text-sky-600 font-semibold hover:underline cursor-pointer"
            >
              Voltar para o Login
            </button>
          </p>
        )}
      </div>
    </div>
  );
}
