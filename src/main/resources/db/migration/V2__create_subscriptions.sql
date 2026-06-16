-- Assinaturas: ligam um usuário a um plano e guardam o estado do pagamento
CREATE TABLE subscriptions (
    id                 BIGSERIAL   PRIMARY KEY,
    user_id            BIGINT      NOT NULL REFERENCES users (id),
    plan_id            BIGINT      NOT NULL REFERENCES plans (id),
    status             VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    external_id        VARCHAR(120) UNIQUE,
    current_period_end TIMESTAMPTZ,
    created_at         TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at         TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX idx_subscriptions_user ON subscriptions (user_id);
CREATE INDEX idx_subscriptions_status ON subscriptions (status);
CREATE INDEX idx_subscriptions_external_id ON subscriptions (external_id);
