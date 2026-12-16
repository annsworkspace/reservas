-- Recria as tabelas do zero (apaga os dados: use só em ambiente de desenvolvimento)
DROP TABLE IF EXISTS reservas, recursos, usuarios CASCADE;

CREATE TABLE usuarios (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    email VARCHAR(120) UNIQUE NOT NULL,
    departamento VARCHAR(80) NOT NULL,
    senha_hash VARCHAR(100) NOT NULL,  -- hash BCrypt, nunca a senha em si
    administrador BOOLEAN NOT NULL DEFAULT FALSE  -- pode cancelar reservas de qualquer pessoa
);

CREATE TABLE recursos (
    id BIGSERIAL PRIMARY KEY,
    nome VARCHAR(100) NOT NULL,
    tipo VARCHAR(30) NOT NULL CHECK (tipo IN ('SALA', 'EQUIPAMENTO')),
    capacidade INT CHECK (capacidade > 0),
    ativo BOOLEAN NOT NULL DEFAULT TRUE
);

-- Nome único sem diferenciar maiúsculas: protege contra duas requisições simultâneas
CREATE UNIQUE INDEX recursos_nome_unico ON recursos (LOWER(nome));

CREATE TABLE reservas (
    id BIGSERIAL PRIMARY KEY,
    recurso_id BIGINT NOT NULL REFERENCES recursos(id),
    usuario_id BIGINT NOT NULL REFERENCES usuarios(id),
    data_inicio TIMESTAMP NOT NULL,
    data_fim TIMESTAMP NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'CONFIRMADA' CHECK (status IN ('CONFIRMADA', 'CANCELADA')),
    observacao VARCHAR(255),
    CHECK (data_fim > data_inicio)
);

-- Acelera a verificação de conflito e o filtro por recurso
CREATE INDEX reservas_recurso_periodo ON reservas (recurso_id, data_inicio, data_fim);