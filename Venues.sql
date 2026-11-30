INSERT INTO VENUES (id, code, name, center, building, capacity, description, allowed_entities_mask) VALUES

-- CTC ------------------------------------------------------------------
('11111111-0000-4000-8000-000000000001', 'AUD-01', 'Auditório do CTC', 'CTC',
 'Bloco A - Direção do CTC', 250,
 'Auditório com projetor, sistema de som e palco.', 2 | 4 | 8),

('11111111-0000-4000-8000-000000000002', 'LAB-01', 'Laboratório de Informática 1', 'CTC',
 'INE - Informática e Estatística', 40,
 '40 computadores com Linux e projetor.', 2),

('11111111-0000-4000-8000-000000000003', 'LAB-02', 'Laboratório de Informática 2', 'CTC',
 'INE - Informática e Estatística', 30,
 '30 computadores com Windows.', 2),

('11111111-0000-4000-8000-000000000004', 'SALA-205', 'Sala de Reuniões do INE', 'CTC',
 'INE - Informática e Estatística', 12,
 'Mesa de reunião e TV para apresentações.', 1 | 2 | 4),

('11111111-0000-4000-8000-000000000005', 'SALA-101', 'Sala 101', 'CTC',
 'EFI - Espaço Físico Integrado', 50,
 'Sala de aula com quadro branco e projetor.', 1 | 2 | 4),

('11111111-0000-4000-8000-000000000006', 'SALA-102', 'Sala 102', 'CTC',
 'EFI - Espaço Físico Integrado', 60,
 'Sala de aula com quadro branco, projetor e ar-condicionado.', 1 | 2 | 4),

('11111111-0000-4000-8000-000000000007', 'VC-01', 'Sala de Videoconferência', 'CTC',
 'EEL - Engenharia Elétrica', 20,
 'Equipamento de videoconferência, câmera e microfones de mesa.', 2 | 8),

-- CFH ------------------------------------------------------------------
('11111111-0000-4000-8000-000000000008', 'AUD-CFH', 'Auditório do CFH', 'CFH',
 'Bloco A', 200,
 'Auditório com projetor, sonorização e acessibilidade.', 2 | 4 | 8),

('11111111-0000-4000-8000-000000000009', 'SEM-01', 'Sala de Seminários', 'CFH',
 'Bloco B', 30,
 'Sala para seminários e rodas de conversa, com mesas móveis.', 1 | 2 | 4),

-- CCE ------------------------------------------------------------------
('11111111-0000-4000-8000-000000000010', 'MM-01', 'Sala Multimeios', 'CCE',
 'Bloco A', 45,
 'Sala com projetor, caixas de som e iluminação ajustável.', 1 | 2 | 4),

-- CSE ------------------------------------------------------------------
('11111111-0000-4000-8000-000000000011', 'AUD-CSE', 'Auditório do CSE', 'CSE',
 'Bloco B', 180,
 'Auditório com projetor e sistema de som.', 2 | 4 | 8),

-- CCS ------------------------------------------------------------------
('11111111-0000-4000-8000-000000000012', 'ANF-01', 'Anfiteatro', 'CCS',
 'Bloco A', 100,
 'Anfiteatro com bancadas escalonadas e projetor.', 2 | 8),

-- CDS ------------------------------------------------------------------
('11111111-0000-4000-8000-000000000013', 'GYM-01', 'Ginásio de Esportes', 'CDS',
 'Ginásio 1', 300,
 'Quadra poliesportiva com arquibancada.', 2 | 4),

('11111111-0000-4000-8000-000000000014', 'PISTA-01', 'Pista de Atletismo', 'CDS',
 'Pista de Atletismo', 500,
 'Pista oficial com arquibancada e vestiários.', 2 | 4),

-- Outros espaços -------------------------------------------------------
('11111111-0000-4000-8000-000000000015', 'ESP-01', 'Espaço de Convivência da BU', 'OUTRO',
 'Biblioteca Universitária (BU)', 80,
 'Espaço aberto para exposições e feiras.', 1 | 2 | 4),

('11111111-0000-4000-8000-000000000016', 'CONV-01', 'Sala de Convenções', 'OUTRO',
 'Centro de Cultura e Eventos', 500,
 'Sala para congressos e grandes eventos, com palco e cabines de tradução.', 2 | 4 | 8),

('11111111-0000-4000-8000-000000000017', 'PLAN-01', 'Cúpula do Planetário', 'OUTRO',
 'Planetário', 60,
 'Cúpula de projeção imersiva para sessões e palestras.', 1 | 2 | 4),

('11111111-0000-4000-8000-000000000018', 'CONS-01', 'Sala do Conselho Universitário', 'OUTRO',
 'Reitoria', 40,
 'Sala de reuniões institucionais.', 8)

ON CONFLICT (id) DO NOTHING;
