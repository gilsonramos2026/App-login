CREATE TABLE tb_users (
    id UUID PRIMARY KEY,
    name VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE,
    phone_number VARCHAR(20) UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    created_at TIMESTAMP WITHOUT TIME ZONE DEFAULT CURRENT_TIMESTAMP,

    -- Garante no próprio banco que o usuário tenha e-mail OU celular
    CONSTRAINT chk_login_identifier CHECK (email IS NOT NULL OR phone_number IS NOT NULL)
);
