-- Reset: removes the old tables (test data only)
DROP TABLE IF EXISTS reservas, recursos, usuarios, products CASCADE;

CREATE TABLE usuarios (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(120) UNIQUE NOT NULL,
    departamento VARCHAR(80) NOT NULL
);

CREATE TABLE recursos (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    tipo VARCHAR(30) NOT NULL,          -- 'SALA' ou 'EQUIPAMENTO'
    capacidade INT,
    ativo BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE reservas (
    id BIGSERIAL PRIMARY KEY,
    recurso_id BIGINT NOT NULL REFERENCES recursos(id),
    usuario_id BIGINT NOT NULL REFERENCES usuarios(id),
    data_inicio TIMESTAMP NOT NULL,
    data_fim TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMADA',  -- 'CONFIRMADA' ou 'CANCELADA'
    observacao VARCHAR(255)
);