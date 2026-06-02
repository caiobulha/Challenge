-- =============================================================
-- Schema inicial — Sistema de Precificação de Recebíveis
-- Executado automaticamente pelo Postgres na primeira inicialização
-- =============================================================

-- Recebíveis cadastrados no sistema
CREATE TABLE IF NOT EXISTS receivables (
    id            UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    type          VARCHAR(20)   NOT NULL,                        -- DUPLICATA, CHEQUE, etc.
    face_value    DECIMAL(15,4) NOT NULL,                        -- Valor de face (nunca FLOAT)
    currency      VARCHAR(3)    NOT NULL DEFAULT 'BRL',          -- BRL ou USD
    due_date      DATE          NOT NULL,                        -- Data de vencimento
    assignor      VARCHAR(255)  NOT NULL,                        -- Cedente
    status        VARCHAR(20)   NOT NULL DEFAULT 'PENDING',      -- PENDING, PRICED
    created_at    TIMESTAMP     NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMP     NOT NULL DEFAULT NOW()
);

-- Histórico de taxas de câmbio (append-only — nunca atualizar registros anteriores)
CREATE TABLE IF NOT EXISTS exchange_rates (
    id            UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    from_currency VARCHAR(3)    NOT NULL,                        -- Ex: USD
    to_currency   VARCHAR(3)    NOT NULL,                        -- Ex: BRL
    rate          DECIMAL(15,6) NOT NULL,                        -- Taxa (mais casas decimais para câmbio)
    created_at    TIMESTAMP     NOT NULL DEFAULT NOW(),
    updated_at    TIMESTAMP     NOT NULL DEFAULT NOW()
);

-- Resultado de cada precificação (snapshot completo no momento do cálculo)
-- Snapshot garante integridade histórica: mesmo que a taxa mude, o registro é imutável
CREATE TABLE IF NOT EXISTS transactions (
    id                  UUID          PRIMARY KEY DEFAULT gen_random_uuid(),
    receivable_id       UUID          NOT NULL REFERENCES receivables(id),
    present_value       DECIMAL(15,4) NOT NULL,                  -- Valor presente calculado
    base_rate           DECIMAL(10,6) NOT NULL,                  -- Taxa base usada no cálculo
    spread              DECIMAL(10,6) NOT NULL,                  -- Spread aplicado (varia por tipo)
    exchange_rate_used  DECIMAL(15,6) NOT NULL,                  -- Câmbio no momento do cálculo
    net_value_brl       DECIMAL(15,4) NOT NULL,                  -- Valor líquido convertido para BRL
    created_at          TIMESTAMP     NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMP     NOT NULL DEFAULT NOW()
);

-- =============================================================
-- Índices para performance no endpoint de extrato (GET /statements)
-- =============================================================
CREATE INDEX IF NOT EXISTS idx_transactions_calculated_at ON transactions(created_at);
CREATE INDEX IF NOT EXISTS idx_receivables_assignor       ON receivables(assignor);
CREATE INDEX IF NOT EXISTS idx_receivables_currency       ON receivables(currency);

-- =============================================================
-- Seed: "Seed inicial com uma taxa padrão para o sistema não iniciar quebrado"
-- =============================================================
INSERT INTO exchange_rates (from_currency, to_currency, rate)
VALUES ('USD', 'BRL', 5.700000);
