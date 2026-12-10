INSERT INTO usuarios (nome, email, departamento) VALUES
    ('Ana Souza',      'ana.souza@empresa.com',      'TI'),
    ('Bruno Lima',     'bruno.lima@empresa.com',     'Financeiro'),
    ('Carla Mendes',   'carla.mendes@empresa.com',   'RH'),
    ('Diego Ferreira', 'diego.ferreira@empresa.com', 'Comercial');

INSERT INTO recursos (nome, tipo, capacidade, ativo) VALUES
    ('Sala de Reunião 1',    'SALA',        8,    TRUE),
    ('Sala de Treinamento',  'SALA',        20,   TRUE),
    ('Notebook Dell 01',     'EQUIPAMENTO', NULL, TRUE),
    ('Projetor Epson',       'EQUIPAMENTO', NULL, TRUE),
    ('Projetor Antigo',      'EQUIPAMENTO', NULL, FALSE);  -- inactive: for testing the 400
    