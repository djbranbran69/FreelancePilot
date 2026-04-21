CREATE TABLE users (
    id            UUID PRIMARY KEY,
    email         VARCHAR(255) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name     VARCHAR(255),
    created_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at    TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_users_email ON users (email);

CREATE TABLE profiles (
    id                 UUID PRIMARY KEY,
    user_id            UUID NOT NULL UNIQUE REFERENCES users(id) ON DELETE CASCADE,
    legal_status       VARCHAR(32) NOT NULL,
    activity_category  VARCHAR(32) NOT NULL,
    default_daily_rate NUMERIC(12, 2) NOT NULL,
    charges_rate       NUMERIC(5, 4) NOT NULL,
    income_tax_rate    NUMERIC(5, 4) NOT NULL DEFAULT 0,
    vat_liable         BOOLEAN NOT NULL DEFAULT FALSE,
    activity_start_date DATE NOT NULL,
    created_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at         TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE TABLE missions (
    id                   UUID PRIMARY KEY,
    user_id              UUID NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    client_name          VARCHAR(255) NOT NULL,
    daily_rate           NUMERIC(12, 2) NOT NULL,
    planned_days         NUMERIC(6, 2) NOT NULL,
    completed_days       NUMERIC(6, 2) NOT NULL DEFAULT 0,
    expected_payment_date DATE,
    status               VARCHAR(32) NOT NULL,
    notes                TEXT,
    created_at           TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at           TIMESTAMP WITH TIME ZONE NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_missions_user ON missions (user_id);
CREATE INDEX idx_missions_status ON missions (user_id, status);
CREATE INDEX idx_missions_expected_payment ON missions (user_id, expected_payment_date);
