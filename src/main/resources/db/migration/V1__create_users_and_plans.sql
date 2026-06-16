-- Usuários da plataforma
CREATE TABLE users (
    id            BIGSERIAL    PRIMARY KEY,
    name          VARCHAR(120) NOT NULL,
    email         VARCHAR(180) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    role          VARCHAR(20)  NOT NULL DEFAULT 'USER',
    created_at    TIMESTAMPTZ  NOT NULL DEFAULT now(),
    updated_at    TIMESTAMPTZ  NOT NULL DEFAULT now()
);

-- Planos de assinatura
CREATE TABLE plans (
    id             BIGSERIAL   PRIMARY KEY,
    name           VARCHAR(80) NOT NULL,
    slug           VARCHAR(60) NOT NULL UNIQUE,
    description    TEXT,
    price_cents    INTEGER     NOT NULL,
    billing_period VARCHAR(20) NOT NULL DEFAULT 'MONTHLY',
    active         BOOLEAN     NOT NULL DEFAULT TRUE
);

-- Planos iniciais (seed)
INSERT INTO plans (name, slug, description, price_cents, billing_period, active) VALUES
    ('Starter', 'starter', 'Para começar: recursos essenciais para uso individual.', 2990, 'MONTHLY', TRUE),
    ('Pro',     'pro',     'Para profissionais: todos os recursos e suporte prioritário.', 7990, 'MONTHLY', TRUE),
    ('Business', 'business', 'Para equipes: usuários ilimitados e relatórios avançados.', 19990, 'MONTHLY', TRUE);
