# AppLogin — Front-end (React 19 + Tailwind CSS)

Interface web desenvolvida em **React 19** e **Tailwind CSS** para consumir e validar a API de autenticação dupla (e-mail ou celular) e controle de permissões (`USER` vs `ADMIN`).

> **Nota:** Este front-end atua como cliente de testes e demonstração visual para o back-end desenvolvido em Java 21 + Spring Boot.

---

## 🛠️ Tecnologias Utilizadas

* **React 19** + **Vite**
* **Tailwind CSS** (estilização responsiva)
* **Fetch API** nativa (com interceptor customizado para injeção automática de Token JWT)
* **Context API** (gerenciamento global de sessão e papel de acesso)

---

## 📂 Arquitetura do Projeto

```text
frontend/
├── src/
│   ├── components/
│   │   ├── Header.jsx       # Barra superior com identificação do papel (ADMIN/USER) e navegação
│   │   └── Footer.jsx       # Rodapé institucional
│   ├── context/
│   │   └── AuthContext.jsx  # Estado global do usuário autenticado e controle de sessão
│   ├── hooks/
│   │   └── useAuth.js       # Hook customizado para consumo do AuthContext
│   ├── pages/
│   │   ├── LoginPage.jsx    # Tela de Login (e-mail/celular), Cadastro e Recuperação de Senha
│   │   ├── PostsPage.jsx    # Feed de publicações (USER apenas lê / ADMIN publica e exclui)
│   │   └── ProfilePage.jsx  # Edição de perfil, exclusão de conta e painel ADMIN de usuários
│   ├── services/
│   │   ├── api.js           # Cliente HTTP base com cabeçalho Authorization: Bearer <token>
│   │   ├── authService.js   # Integração com endpoints /api/auth/**
│   │   └── postService.js   # Integração com endpoints /api/posts/**
│   ├── App.jsx              # Controle de rotas/telas conforme estado de autenticação
│   ├── index.css            # Importação do Tailwind CSS
│   └── main.jsx             # Ponto de entrada da aplicação
└── package.json
```

---

## ✨ Funcionalidades Implementadas

* **Autenticação Dupla:** Login e cadastro utilizando **número de celular** (padrão E.164, ex: `+5516999998888`) ou **e-mail**.
* **Fluxo de Recuperação de Senha:** Solicitação de código numérico de 6 dígitos e redefinição de senha diretamente na tela de acesso.
* **Controle Visual por Papel (`Role`):**
  * **`USER`:** Visualiza apenas o feed de publicações e pode editar/excluir sua própria conta.
  * **`ADMIN`:** Além das funções de leitura, tem acesso ao formulário de criação/exclusão de publicações e à listagem/remoção de usuários do sistema.
* **Persistência de Sessão:** Armazenamento do Token JWT no `localStorage` com validação automática ao recarregar a página (`GET /api/auth/me`).

---

## 🚀 Como Executar Localmente

### Pré-requisitos
* **Node.js** (v20 ou superior)
* **Back-end (API Spring Boot)** rodando em `http://localhost:8080`

### Passo a passo

1. Acesse a pasta do front-end:
   ```bash
   cd frontend
   ```

2. Instale as dependências:
   ```bash
   npm install
   ```

3. Inicie o servidor de desenvolvimento:
   ```bash
   npm run dev
   ```

4. Acesse no navegador:
   ```text
   http://localhost:5173
   ```

---

## 🔗 Conexão com a API

A URL base da API está configurada no arquivo `src/services/api.js`:

```javascript
const BASE_URL = 'http://localhost:8080/api';
```

Caso altere a porta do servidor Spring Boot, basta atualizar essa constante.
