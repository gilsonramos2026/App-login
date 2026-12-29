import { useState } from 'react';
import { AuthProvider } from './context/AuthContext';
import { useAuth } from './hooks/useAuth';
import { Header } from './components/Header';
import { Footer } from './components/Footer';
import { LoginPage } from './pages/LoginPage';
import { PostsPage } from './pages/PostsPage';
import { ProfilePage } from './pages/ProfilePage';

function MainContent() {
  const { user, loading } = useAuth();
  const [activeTab, setActiveTab] = useState('posts');

  if (loading) {
    return <div className="text-center py-20 text-slate-500">Carregando...</div>;
  }

  return (
    <div className="min-h-screen flex flex-col bg-slate-50">
      <Header activeTab={activeTab} setActiveTab={setActiveTab} />
      <main className="flex-1">
        {!user ? (
          <LoginPage />
        ) : activeTab === 'posts' ? (
          <PostsPage />
        ) : (
          <ProfilePage />
        )}
      </main>
      <Footer />
    </div>
  );
}

export default function App() {
  return (
    <AuthProvider>
      <MainContent />
    </AuthProvider>
  );
}
