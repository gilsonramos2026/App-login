import { useState, useEffect } from 'react';
import { useAuth } from '../hooks/useAuth';
import { postService } from '../services/postService';

export function PostsPage() {
  const { isAdmin } = useAuth();
  const [posts, setPosts] = useState([]);
  const [title, setTitle] = useState('');
  const [content, setContent] = useState('');
  const [error, setError] = useState('');

  const loadPosts = async () => {
    try {
      const data = await postService.getAll();
      setPosts(data);
    } catch (err) {
      setError(err.message);
    }
  };

  useEffect(() => {
    loadPosts();
  }, []);

  const handleCreate = async (e) => {
    e.preventDefault();
    setError('');
    try {
      await postService.create({ title, content });
      setTitle('');
      setContent('');
      loadPosts();
    } catch (err) {
      setError(err.message);
    }
  };

  const handleDelete = async (id) => {
    try {
      await postService.delete(id);
      loadPosts();
    } catch (err) {
      setError(err.message);
    }
  };

  return (
    <div className="max-w-4xl mx-auto px-4 py-8 space-y-8">
      {error && <div className="p-3 bg-red-100 text-red-700 rounded text-sm">{error}</div>}

      {/* Apenas ADMIN enxerga o formulário para digitar/publicar */}
      {isAdmin ? (
        <section className="bg-white p-6 rounded-xl shadow-sm border border-amber-300">
          <h2 className="text-lg font-bold text-slate-800 mb-4">
            Painel do Administrador — Novo Conteúdo
          </h2>
          <form onSubmit={handleCreate} className="space-y-4">
            <input
              type="text"
              required
              placeholder="Título da postagem"
              value={title}
              onChange={(e) => setTitle(e.target.value)}
              className="w-full border border-slate-300 rounded-lg px-3 py-2"
            />
            <textarea
              required
              rows="3"
              placeholder="Digite o conteúdo aqui..."
              value={content}
              onChange={(e) => setContent(e.target.value)}
              className="w-full border border-slate-300 rounded-lg px-3 py-2"
            />
            <button
              type="submit"
              className="bg-amber-500 hover:bg-amber-600 text-slate-950 font-semibold px-5 py-2 rounded-lg transition cursor-pointer"
            >
              Publicar Conteúdo
            </button>
          </form>
        </section>
      ) : (
        <div className="bg-sky-50 border border-sky-200 text-sky-800 px-4 py-3 rounded-lg text-sm">
          Você está logado como <strong>USER</strong> (modo apenas leitura).
        </div>
      )}

      {/* Lista de conteúdos (visível para USER e ADMIN) */}
      <section className="space-y-4">
        <h3 className="text-xl font-bold text-slate-800">Publicações</h3>

        {posts.length === 0 ? (
          <p className="text-slate-500 text-sm">Nenhum conteúdo publicado ainda.</p>
        ) : (
          posts.map((post) => (
            <article
              key={post.id}
              className="bg-white p-5 rounded-xl shadow-sm border border-slate-200 flex justify-between items-start gap-4"
            >
              <div>
                <h4 className="font-bold text-lg text-slate-900">{post.title}</h4>
                <p className="text-slate-600 mt-1 whitespace-pre-line">{post.content}</p>
              </div>

              {isAdmin && (
                <button
                  onClick={() => handleDelete(post.id)}
                  className="text-xs bg-red-100 hover:bg-red-200 text-red-700 font-semibold px-3 py-1.5 rounded transition cursor-pointer"
                >
                  Excluir
                </button>
              )}
            </article>
          ))
        )}
      </section>
    </div>
  );
}
