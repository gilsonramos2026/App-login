import { useAuth } from '../hooks/useAuth';

export function Header({ activeTab, setActiveTab }) {
  const { user, isAdmin, logout } = useAuth();

  return (
    <header className="bg-slate-900 text-white shadow">
      <div className="max-w-5xl mx-auto px-4 py-4 flex flex-wrap justify-between items-center gap-4">
        <div className="flex items-center gap-4">
          <span className="text-xl font-bold tracking-tight">AppLogin</span>
          {user && (
            <>
              <span
                className={`text-xs font-semibold px-2.5 py-0.5 rounded-full ${
                  isAdmin ? 'bg-amber-500 text-slate-950' : 'bg-sky-600 text-white'
                }`}
              >
                {user.role}
              </span>

              <nav className="flex gap-2 ml-4">
                <button
                  onClick={() => setActiveTab('posts')}
                  className={`px-3 py-1 rounded text-sm font-medium transition cursor-pointer ${
                    activeTab === 'posts'
                      ? 'bg-slate-700 text-white'
                      : 'text-slate-300 hover:text-white'
                  }`}
                >
                  Publicações
                </button>
                <button
                  onClick={() => setActiveTab('profile')}
                  className={`px-3 py-1 rounded text-sm font-medium transition cursor-pointer ${
                    activeTab === 'profile'
                      ? 'bg-slate-700 text-white'
                      : 'text-slate-300 hover:text-white'
                  }`}
                >
                  Minha Conta
                </button>
              </nav>
            </>
          )}
        </div>

        {user && (
          <div className="flex items-center gap-4 text-sm">
            <span className="text-slate-300 hidden sm:inline">
              Olá, <strong>{user.name}</strong>
            </span>
            <button
              onClick={logout}
              className="bg-red-600 hover:bg-red-700 px-3 py-1.5 rounded font-medium transition cursor-pointer"
            >
              Sair
            </button>
          </div>
        )}
      </div>
    </header>
  );
}
