CREATE EXTENSION IF NOT EXISTS "pgcrypto";

CREATE TABLE app_user (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    login VARCHAR(100) NOT NULL UNIQUE,
    password_hash VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE devices (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    device_code VARCHAR(50) NOT NULL UNIQUE,
    merchant_name VARCHAR(255) NOT NULL,
    location VARCHAR(255),
    status VARCHAR(20) NOT NULL,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE bank_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    account_number VARCHAR(34) NOT NULL UNIQUE,
    account_name VARCHAR(255) NOT NULL,
    currency CHAR(3) NOT NULL,
    account_type VARCHAR(30) NOT NULL,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE device_bank_accounts (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    device_id UUID NOT NULL REFERENCES devices(id),
    bank_account_id UUID NOT NULL REFERENCES bank_accounts(id),
    currency CHAR(3) NOT NULL,
    valid_from DATE NOT NULL,
    valid_to DATE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX uq_device_bank_accounts_active
    ON device_bank_accounts (device_id, currency, valid_from);

CREATE TABLE currencies (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    curr_code CHAR(3) NOT NULL,
    rate_date DATE NOT NULL,
    rate_to_kgs NUMERIC(18, 6) NOT NULL CHECK (rate_to_kgs > 0),
    source VARCHAR(100) NOT NULL DEFAULT 'NBKR',
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_currency_rate UNIQUE (curr_code, rate_date)
);

CREATE TABLE registries (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    mpc_registry_id VARCHAR(100) NOT NULL UNIQUE,
    registry_date DATE NOT NULL,
    received_at TIMESTAMPTZ NOT NULL,
    total_records INT NOT NULL,
    status VARCHAR(20) NOT NULL,
    processed_at TIMESTAMPTZ,
    error_details TEXT
);

CREATE TABLE transactions (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    registry_id UUID NOT NULL REFERENCES registries(id),
    device_code VARCHAR(50) NOT NULL,
    oper_date_time TIMESTAMPTZ NOT NULL,
    curr CHAR(3) NOT NULL,
    amnt NUMERIC(18, 2) NOT NULL CHECK (amnt >= 0),
    amnt_kgs NUMERIC(18, 2),
    card_number_masked VARCHAR(32) NOT NULL,
    external_transaction_id VARCHAR(100),
    status VARCHAR(20) NOT NULL,
    error_code VARCHAR(50),
    error_details TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX idx_transactions_registry_status ON transactions (registry_id, status);
CREATE INDEX idx_transactions_oper_date_time ON transactions (oper_date_time);
CREATE INDEX idx_transactions_device_code ON transactions (device_code);

CREATE TABLE postings (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    registry_id UUID NOT NULL REFERENCES registries(id),
    device_code VARCHAR(50) NOT NULL,
    currency CHAR(3) NOT NULL,
    debit_account_id UUID NOT NULL REFERENCES bank_accounts(id),
    credit_account_id UUID NOT NULL REFERENCES bank_accounts(id),
    total_amount NUMERIC(18, 2) NOT NULL,
    total_amount_kgs NUMERIC(18, 2) NOT NULL,
    tx_count INT NOT NULL,
    status VARCHAR(20) NOT NULL,
    external_reference VARCHAR(100),
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    processed_at TIMESTAMPTZ
);

CREATE TABLE audit_log (
    id BIGSERIAL PRIMARY KEY,
    event_time TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    event_type VARCHAR(50) NOT NULL,
    user_login VARCHAR(100),
    entity_type VARCHAR(50),
    entity_id VARCHAR(100),
    description TEXT NOT NULL,
    ip_address VARCHAR(45),
    result VARCHAR(20) NOT NULL
);
