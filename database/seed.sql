-- Senha de todos os usuários de exemplo: senha123 (abaixo está o hash BCrypt dela)
INSERT INTO usuarios (nome, email, departamento, senha_hash, administrador) VALUES
    ('Ana Souza',      'ana.souza@empresa.com',      'TI',         '$2a$10$dEf83dT.PEiv8Ee8wGhUc.bbbyy0SUWZ3U8y0/4FxKuJpudvsYVw.', FALSE),
    ('Bruno Lima',     'bruno.lima@empresa.com',     'Financeiro', '$2a$10$dEf83dT.PEiv8Ee8wGhUc.bbbyy0SUWZ3U8y0/4FxKuJpudvsYVw.', FALSE),
    ('Carla Mendes',   'carla.mendes@empresa.com',   'RH',         '$2a$10$dEf83dT.PEiv8Ee8wGhUc.bbbyy0SUWZ3U8y0/4FxKuJpudvsYVw.', FALSE),
    ('Diego Ferreira', 'diego.ferreira@empresa.com', 'Comercial',  '$2a$10$dEf83dT.PEiv8Ee8wGhUc.bbbyy0SUWZ3U8y0/4FxKuJpudvsYVw.', FALSE),
    ('Admin',          'admin@admin.com',            'Admin',      '$2a$10$dEf83dT.PEiv8Ee8wGhUc.bbbyy0SUWZ3U8y0/4FxKuJpudvsYVw.', TRUE);

INSERT INTO recursos (nome, tipo, capacidade, ativo) VALUES
    ('Sala de Reunião 1',    'SALA',        8,    TRUE),
    ('Sala de Treinamento',  'SALA',        20,   TRUE),
    ('Notebook Dell 01',     'EQUIPAMENTO', NULL, TRUE),
    ('Projetor Epson',       'EQUIPAMENTO', NULL, TRUE),
    ('Projetor Antigo',      'EQUIPAMENTO', NULL, FALSE);  -- inativo: para testar o erro 400