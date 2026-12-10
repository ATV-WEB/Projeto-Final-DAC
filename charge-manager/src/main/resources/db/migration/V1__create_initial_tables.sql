CREATE TABLE clientes (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    nome VARCHAR(150) NOT NULL,
    email VARCHAR(254),
    cpf VARCHAR(11) UNIQUE,
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT clientes_cpf_format CHECK (cpf IS NULL OR cpf ~ '^[0-9]{11}$')
);

CREATE TABLE cobrancas (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    cliente_id UUID NOT NULL REFERENCES clientes(id),
    valor NUMERIC(12, 2) NOT NULL CHECK (valor > 0),
    status VARCHAR(20) NOT NULL DEFAULT 'PENDING'
        CHECK (status IN ('PENDING', 'REGISTERED', 'CANCELED', 'PAID')),
    codigo_pix TEXT,
    txid_externo VARCHAR(100),
    criado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP,
    atualizado_em TIMESTAMPTZ NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_cobrancas_cliente_id ON cobrancas(cliente_id);
CREATE UNIQUE INDEX idx_cobrancas_txid_externo
    ON cobrancas(txid_externo) WHERE txid_externo IS NOT NULL;
