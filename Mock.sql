-- ---------------------------------------------------------------------
-- USUÁRIOS
-- ---------------------------------------------------------------------
INSERT INTO USERS (id, full_name, email, password, entity, role) VALUES
-- Gestores
('00000000-0000-4000-8000-000000000001', 'Admin',                 'admin@ufsc.br',   '$2a$10$PIdkBWmsgIAnE7gHjmDe6uu8ikRPVlU2Zdk4uhPOqKvZs1sJj1jqa', 'MANAGER',      'ADMIN'),
('00000000-0000-4000-8000-000000000002', 'Fernanda Lima',         'gestao@ufsc.br',  '$2a$10$PIdkBWmsgIAnE7gHjmDe6uu8ikRPVlU2Zdk4uhPOqKvZs1sJj1jqa', 'MANAGER',      'ADMIN'),
-- Professores
('00000000-0000-4000-8000-000000000003', 'Maria Silva',           'maria@ufsc.br',   '$2a$10$PIdkBWmsgIAnE7gHjmDe6uu8ikRPVlU2Zdk4uhPOqKvZs1sJj1jqa', 'PROFESSOR',    'USER'),
('00000000-0000-4000-8000-000000000004', 'Carlos Eduardo Pereira','carlos@ufsc.br',  '$2a$10$PIdkBWmsgIAnE7gHjmDe6uu8ikRPVlU2Zdk4uhPOqKvZs1sJj1jqa', 'PROFESSOR',    'USER'),
('00000000-0000-4000-8000-000000000005', 'Ana Beatriz Costa',     'ana@ufsc.br',     '$2a$10$PIdkBWmsgIAnE7gHjmDe6uu8ikRPVlU2Zdk4uhPOqKvZs1sJj1jqa', 'PROFESSOR',    'USER'),
-- Estudantes
('00000000-0000-4000-8000-000000000006', 'João Souza',            'joao@ufsc.br',    '$2a$10$PIdkBWmsgIAnE7gHjmDe6uu8ikRPVlU2Zdk4uhPOqKvZs1sJj1jqa', 'STUDENT',      'USER'),
('00000000-0000-4000-8000-000000000007', 'Larissa Mendes',        'larissa@ufsc.br', '$2a$10$PIdkBWmsgIAnE7gHjmDe6uu8ikRPVlU2Zdk4uhPOqKvZs1sJj1jqa', 'STUDENT',      'USER'),
('00000000-0000-4000-8000-000000000008', 'Pedro Henrique Alves',  'pedro@ufsc.br',   '$2a$10$PIdkBWmsgIAnE7gHjmDe6uu8ikRPVlU2Zdk4uhPOqKvZs1sJj1jqa', 'STUDENT',      'USER'),
-- Organizações
('00000000-0000-4000-8000-000000000009', 'Centro Acadêmico de Computação (CACOMP)', 'cacomp@ufsc.br', '$2a$10$PIdkBWmsgIAnE7gHjmDe6uu8ikRPVlU2Zdk4uhPOqKvZs1sJj1jqa', 'ORGANIZATION', 'USER'),
('00000000-0000-4000-8000-000000000010', 'Empresa Júnior Tech UFSC',               'ejtech@ufsc.br', '$2a$10$PIdkBWmsgIAnE7gHjmDe6uu8ikRPVlU2Zdk4uhPOqKvZs1sJj1jqa', 'ORGANIZATION', 'USER')
ON CONFLICT DO NOTHING;


-- ---------------------------------------------------------------------
-- ALOCAÇÕES
-- ---------------------------------------------------------------------
INSERT INTO ALLOCATIONS (id, venue_id, requester_id, start_time, end_time, status, created_at, reviewer_id, reviewed_at, rejection_reason) VALUES

-- Maria Silva (professora) ---------------------------------------------
-- A01 APPROVED  | Auditório CTC
('22222222-0000-4000-8000-000000000001', '11111111-0000-4000-8000-000000000001', '00000000-0000-4000-8000-000000000003',
 (CURRENT_DATE + 10) + TIME '09:00', (CURRENT_DATE + 10) + TIME '18:00', 'APPROVED',
 now() - interval '5 days', '00000000-0000-4000-8000-000000000001', now() - interval '4 days', NULL),
-- A02 APPROVED  | Lab 1
('22222222-0000-4000-8000-000000000002', '11111111-0000-4000-8000-000000000002', '00000000-0000-4000-8000-000000000003',
 (CURRENT_DATE + 4) + TIME '14:00', (CURRENT_DATE + 4) + TIME '18:00', 'APPROVED',
 now() - interval '3 days', '00000000-0000-4000-8000-000000000002', now() - interval '2 days', NULL),
-- A03 PENDING   | Sala de Reuniões INE
('22222222-0000-4000-8000-000000000003', '11111111-0000-4000-8000-000000000004', '00000000-0000-4000-8000-000000000003',
 (CURRENT_DATE + 6) + TIME '10:00', (CURRENT_DATE + 6) + TIME '12:00', 'PENDING',
 now() - interval '3 hours', NULL, NULL, NULL),
-- A04 CANCELED  | Lab 2 (evento cancelado)
('22222222-0000-4000-8000-000000000004', '11111111-0000-4000-8000-000000000003', '00000000-0000-4000-8000-000000000003',
 (CURRENT_DATE + 8) + TIME '09:00', (CURRENT_DATE + 8) + TIME '12:00', 'CANCELED',
 now() - interval '6 days', '00000000-0000-4000-8000-000000000001', now() - interval '5 days', NULL),
-- A05 APPROVED  | Sala 101 (evento que já aconteceu)
('22222222-0000-4000-8000-000000000005', '11111111-0000-4000-8000-000000000005', '00000000-0000-4000-8000-000000000003',
 (CURRENT_DATE - 15) + TIME '14:00', (CURRENT_DATE - 15) + TIME '17:00', 'APPROVED',
 now() - interval '25 days', '00000000-0000-4000-8000-000000000001', now() - interval '24 days', NULL),
-- A06 CANCELED  | Auditório CTC (evento suspenso: alocação órfã)
('22222222-0000-4000-8000-000000000006', '11111111-0000-4000-8000-000000000001', '00000000-0000-4000-8000-000000000003',
 (CURRENT_DATE + 12) + TIME '19:00', (CURRENT_DATE + 12) + TIME '21:00', 'CANCELED',
 now() - interval '8 days', '00000000-0000-4000-8000-000000000001', now() - interval '7 days', NULL),
-- A07 CANCELED  | Anfiteatro CCS (evento suspenso que já passou da data)
('22222222-0000-4000-8000-000000000007', '11111111-0000-4000-8000-000000000012', '00000000-0000-4000-8000-000000000003',
 (CURRENT_DATE - 5) + TIME '14:00', (CURRENT_DATE - 5) + TIME '16:00', 'CANCELED',
 now() - interval '20 days', '00000000-0000-4000-8000-000000000002', now() - interval '19 days', NULL),

-- Carlos Eduardo (professor) -------------------------------------------
-- A08 APPROVED  | Sala de Convenções (3 dias)
('22222222-0000-4000-8000-000000000008', '11111111-0000-4000-8000-000000000016', '00000000-0000-4000-8000-000000000004',
 (CURRENT_DATE + 20) + TIME '08:00', (CURRENT_DATE + 22) + TIME '18:00', 'APPROVED',
 now() - interval '10 days', '00000000-0000-4000-8000-000000000001', now() - interval '9 days', NULL),
-- A09 PENDING   | Auditório CFH
('22222222-0000-4000-8000-000000000009', '11111111-0000-4000-8000-000000000008', '00000000-0000-4000-8000-000000000004',
 (CURRENT_DATE + 15) + TIME '19:00', (CURRENT_DATE + 15) + TIME '21:30', 'PENDING',
 now() - interval '1 day', NULL, NULL, NULL),
-- A10 APPROVED  | Videoconferência
('22222222-0000-4000-8000-000000000010', '11111111-0000-4000-8000-000000000007', '00000000-0000-4000-8000-000000000004',
 (CURRENT_DATE + 3) + TIME '10:00', (CURRENT_DATE + 3) + TIME '11:30', 'APPROVED',
 now() - interval '4 days', '00000000-0000-4000-8000-000000000002', now() - interval '3 days', NULL),
-- A11 REJECTED  | Lab 2
('22222222-0000-4000-8000-000000000011', '11111111-0000-4000-8000-000000000003', '00000000-0000-4000-8000-000000000004',
 (CURRENT_DATE + 9) + TIME '13:30', (CURRENT_DATE + 9) + TIME '17:30', 'REJECTED',
 now() - interval '2 days', '00000000-0000-4000-8000-000000000002', now() - interval '1 day',
 'Laboratório reservado para manutenção dos equipamentos no período.'),
-- A12 CANCELED  | Ginásio (conflito com A13)
('22222222-0000-4000-8000-000000000012', '11111111-0000-4000-8000-000000000013', '00000000-0000-4000-8000-000000000004',
 (CURRENT_DATE + 18) + TIME '08:00', (CURRENT_DATE + 18) + TIME '17:00', 'CANCELED',
 now() - interval '6 days', NULL, NULL,
 'Conflito de horários com outro evento para o mesmo período e espaço.'),

-- Ana Beatriz (professora) ---------------------------------------------
-- A13 APPROVED  | Ginásio
('22222222-0000-4000-8000-000000000013', '11111111-0000-4000-8000-000000000013', '00000000-0000-4000-8000-000000000005',
 (CURRENT_DATE + 18) + TIME '08:00', (CURRENT_DATE + 18) + TIME '17:00', 'APPROVED',
 now() - interval '12 days', '00000000-0000-4000-8000-000000000001', now() - interval '11 days', NULL),
-- A14 APPROVED  | Pista de Atletismo
('22222222-0000-4000-8000-000000000014', '11111111-0000-4000-8000-000000000014', '00000000-0000-4000-8000-000000000005',
 (CURRENT_DATE + 25) + TIME '08:00', (CURRENT_DATE + 25) + TIME '18:00', 'APPROVED',
 now() - interval '7 days', '00000000-0000-4000-8000-000000000002', now() - interval '6 days', NULL),
-- A15 PENDING   | Planetário
('22222222-0000-4000-8000-000000000015', '11111111-0000-4000-8000-000000000017', '00000000-0000-4000-8000-000000000005',
 (CURRENT_DATE + 11) + TIME '18:00', (CURRENT_DATE + 11) + TIME '21:00', 'PENDING',
 now() - interval '5 hours', NULL, NULL, NULL),
-- A16 APPROVED  | Planetário
('22222222-0000-4000-8000-000000000016', '11111111-0000-4000-8000-000000000017', '00000000-0000-4000-8000-000000000005',
 (CURRENT_DATE + 5) + TIME '19:00', (CURRENT_DATE + 5) + TIME '20:30', 'APPROVED',
 now() - interval '9 days', '00000000-0000-4000-8000-000000000001', now() - interval '8 days', NULL),

-- João Souza (estudante) -----------------------------------------------
-- A17 APPROVED  | Sala de Reuniões INE
('22222222-0000-4000-8000-000000000017', '11111111-0000-4000-8000-000000000004', '00000000-0000-4000-8000-000000000006',
 (CURRENT_DATE + 1) + TIME '16:00', (CURRENT_DATE + 1) + TIME '18:00', 'APPROVED',
 now() - interval '2 days', '00000000-0000-4000-8000-000000000002', now() - interval '1 day', NULL),
-- A18 PENDING   | Sala 101
('22222222-0000-4000-8000-000000000018', '11111111-0000-4000-8000-000000000005', '00000000-0000-4000-8000-000000000006',
 (CURRENT_DATE + 7) + TIME '09:00', (CURRENT_DATE + 7) + TIME '11:00', 'PENDING',
 now() - interval '30 minutes', NULL, NULL, NULL),

-- Larissa Mendes (estudante) -------------------------------------------
-- A19 APPROVED  | Espaço de Convivência BU
('22222222-0000-4000-8000-000000000019', '11111111-0000-4000-8000-000000000015', '00000000-0000-4000-8000-000000000007',
 (CURRENT_DATE + 14) + TIME '10:00', (CURRENT_DATE + 14) + TIME '16:00', 'APPROVED',
 now() - interval '8 days', '00000000-0000-4000-8000-000000000001', now() - interval '7 days', NULL),
-- A20 CANCELED  | Sala de Seminários CFH (evento cancelado)
('22222222-0000-4000-8000-000000000020', '11111111-0000-4000-8000-000000000009', '00000000-0000-4000-8000-000000000007',
 (CURRENT_DATE + 6) + TIME '14:00', (CURRENT_DATE + 6) + TIME '17:00', 'CANCELED',
 now() - interval '5 days', '00000000-0000-4000-8000-000000000002', now() - interval '4 days', NULL),

-- Pedro Henrique (estudante) -------------------------------------------
-- A21 PENDING   | Sala Multimeios CCE
('22222222-0000-4000-8000-000000000021', '11111111-0000-4000-8000-000000000010', '00000000-0000-4000-8000-000000000008',
 (CURRENT_DATE + 16) + TIME '09:00', (CURRENT_DATE + 16) + TIME '18:00', 'PENDING',
 now() - interval '1 day', NULL, NULL, NULL),

-- CACOMP (organização) -------------------------------------------------
-- A22 APPROVED  | Auditório CTC
('22222222-0000-4000-8000-000000000022', '11111111-0000-4000-8000-000000000001', '00000000-0000-4000-8000-000000000009',
 (CURRENT_DATE + 21) + TIME '08:00', (CURRENT_DATE + 21) + TIME '20:00', 'APPROVED',
 now() - interval '14 days', '00000000-0000-4000-8000-000000000001', now() - interval '13 days', NULL),
-- A23 PENDING   | Espaço de Convivência BU
('22222222-0000-4000-8000-000000000023', '11111111-0000-4000-8000-000000000015', '00000000-0000-4000-8000-000000000009',
 (CURRENT_DATE + 17) + TIME '14:00', (CURRENT_DATE + 17) + TIME '18:00', 'PENDING',
 now() - interval '2 hours', NULL, NULL, NULL),

-- Empresa Júnior (organização) -----------------------------------------
-- A24 APPROVED  | Auditório CSE
('22222222-0000-4000-8000-000000000024', '11111111-0000-4000-8000-000000000011', '00000000-0000-4000-8000-000000000010',
 (CURRENT_DATE + 19) + TIME '09:00', (CURRENT_DATE + 19) + TIME '17:00', 'APPROVED',
 now() - interval '11 days', '00000000-0000-4000-8000-000000000002', now() - interval '10 days', NULL),
-- A25 CANCELED  | Sala 101 (evento suspenso: alocação órfã)
('22222222-0000-4000-8000-000000000025', '11111111-0000-4000-8000-000000000005', '00000000-0000-4000-8000-000000000010',
 (CURRENT_DATE + 23) + TIME '14:00', (CURRENT_DATE + 23) + TIME '17:00', 'CANCELED',
 now() - interval '9 days', '00000000-0000-4000-8000-000000000001', now() - interval '8 days', NULL),
-- A26 APPROVED  | Espaço de Convivência BU (evento que já aconteceu)
('22222222-0000-4000-8000-000000000026', '11111111-0000-4000-8000-000000000015', '00000000-0000-4000-8000-000000000010',
 (CURRENT_DATE - 30) + TIME '09:00', (CURRENT_DATE - 30) + TIME '17:00', 'APPROVED',
 now() - interval '45 days', '00000000-0000-4000-8000-000000000001', now() - interval '44 days', NULL)
ON CONFLICT (id) DO NOTHING;


-- ---------------------------------------------------------------------
-- EVENTOS
-- ---------------------------------------------------------------------
INSERT INTO EVENTS (id, title, description, status, allocation_id, creator_id, period_start, period_end) VALUES

-- Maria Silva ----------------------------------------------------------
('33333333-0000-4000-8000-000000000001', 'Semana de Engenharia de Software',
 'Palestras e mesas-redondas sobre práticas modernas de engenharia de software.',
 'ACTIVE', '22222222-0000-4000-8000-000000000001', '00000000-0000-4000-8000-000000000003',
 (CURRENT_DATE + 10) + TIME '09:00', (CURRENT_DATE + 10) + TIME '18:00'),

('33333333-0000-4000-8000-000000000002', 'Workshop de Docker e Kubernetes',
 'Oficina prática de conteinerização e orquestração.',
 'ACTIVE', '22222222-0000-4000-8000-000000000002', '00000000-0000-4000-8000-000000000003',
 (CURRENT_DATE + 4) + TIME '14:00', (CURRENT_DATE + 4) + TIME '18:00'),

('33333333-0000-4000-8000-000000000003', 'Defesa de Mestrado - PPGCC',
 'Defesa pública de dissertação do programa de pós-graduação.',
 'PENDING', '22222222-0000-4000-8000-000000000003', '00000000-0000-4000-8000-000000000003',
 (CURRENT_DATE + 6) + TIME '10:00', (CURRENT_DATE + 6) + TIME '12:00'),

-- Sem espaço, começa em menos de 24h (útil para testar lembretes)
('33333333-0000-4000-8000-000000000004', 'Reunião do Grupo de Pesquisa',
 'Alinhamento quinzenal do grupo de pesquisa.',
 'NO_ALLOCATIONS', NULL, '00000000-0000-4000-8000-000000000003',
 now() + interval '20 hours', now() + interval '22 hours'),

('33333333-0000-4000-8000-000000000005', 'Minicurso de LaTeX',
 'Introdução à escrita de artigos e trabalhos em LaTeX.',
 'CANCELED', '22222222-0000-4000-8000-000000000004', '00000000-0000-4000-8000-000000000003',
 (CURRENT_DATE + 8) + TIME '09:00', (CURRENT_DATE + 8) + TIME '12:00'),

('33333333-0000-4000-8000-000000000006', 'Seminário de Bancos de Dados',
 'Apresentação dos trabalhos finais da disciplina.',
 'ACTIVE', '22222222-0000-4000-8000-000000000005', '00000000-0000-4000-8000-000000000003',
 (CURRENT_DATE - 15) + TIME '14:00', (CURRENT_DATE - 15) + TIME '17:00'),

('33333333-0000-4000-8000-000000000007', 'Palestra sobre IA Generativa',
 'Palestra aberta sobre aplicações de IA generativa na pesquisa.',
 'SUSPENDED', NULL, '00000000-0000-4000-8000-000000000003',
 (CURRENT_DATE + 12) + TIME '19:00', (CURRENT_DATE + 12) + TIME '21:00'),

-- Suspenso e com data já passada (dispara EVENT_SUSPENDED_PAST_DATE)
('33333333-0000-4000-8000-000000000008', 'Colóquio de Matemática Aplicada',
 'Colóquio com pesquisadores convidados.',
 'SUSPENDED', NULL, '00000000-0000-4000-8000-000000000003',
 (CURRENT_DATE - 5) + TIME '14:00', (CURRENT_DATE - 5) + TIME '16:00'),

-- Carlos Eduardo -------------------------------------------------------
('33333333-0000-4000-8000-000000000009', 'Congresso de Automação Industrial',
 'Três dias de palestras, minicursos e exposição de empresas.',
 'ACTIVE', '22222222-0000-4000-8000-000000000008', '00000000-0000-4000-8000-000000000004',
 (CURRENT_DATE + 20) + TIME '08:00', (CURRENT_DATE + 22) + TIME '18:00'),

('33333333-0000-4000-8000-000000000010', 'Aula Magna de Abertura do Semestre',
 'Aula inaugural aberta a toda a comunidade.',
 'PENDING', '22222222-0000-4000-8000-000000000009', '00000000-0000-4000-8000-000000000004',
 (CURRENT_DATE + 15) + TIME '19:00', (CURRENT_DATE + 15) + TIME '21:30'),

('33333333-0000-4000-8000-000000000011', 'Webinar com Pesquisadores Internacionais',
 'Transmissão ao vivo com convidados do exterior.',
 'ACTIVE', '22222222-0000-4000-8000-000000000010', '00000000-0000-4000-8000-000000000004',
 (CURRENT_DATE + 3) + TIME '10:00', (CURRENT_DATE + 3) + TIME '11:30'),

-- Pedido de alocação rejeitado: evento volta a NO_ALLOCATIONS mas mantém o vínculo
('33333333-0000-4000-8000-000000000012', 'Oficina de Prototipagem',
 'Montagem de protótipos com placas e sensores.',
 'NO_ALLOCATIONS', '22222222-0000-4000-8000-000000000011', '00000000-0000-4000-8000-000000000004',
 (CURRENT_DATE + 9) + TIME '13:30', (CURRENT_DATE + 9) + TIME '17:30'),

-- Alocação cancelada por conflito: evento volta a NO_ALLOCATIONS
('33333333-0000-4000-8000-000000000013', 'Feira de Projetos Integradores',
 'Exposição dos projetos integradores das turmas de engenharia.',
 'NO_ALLOCATIONS', '22222222-0000-4000-8000-000000000012', '00000000-0000-4000-8000-000000000004',
 (CURRENT_DATE + 18) + TIME '08:00', (CURRENT_DATE + 18) + TIME '17:00'),

-- Ana Beatriz ----------------------------------------------------------
('33333333-0000-4000-8000-000000000014', 'Simpósio de Educação Física e Saúde',
 'Simpósio com apresentações de trabalhos e atividades práticas.',
 'ACTIVE', '22222222-0000-4000-8000-000000000013', '00000000-0000-4000-8000-000000000005',
 (CURRENT_DATE + 18) + TIME '08:00', (CURRENT_DATE + 18) + TIME '17:00'),

('33333333-0000-4000-8000-000000000015', 'Torneio Interdepartamental',
 'Competição de atletismo entre departamentos.',
 'ACTIVE', '22222222-0000-4000-8000-000000000014', '00000000-0000-4000-8000-000000000005',
 (CURRENT_DATE + 25) + TIME '08:00', (CURRENT_DATE + 25) + TIME '18:00'),

('33333333-0000-4000-8000-000000000016', 'Mostra de Cinema Documentário',
 'Sessões de documentários seguidas de debate.',
 'PENDING', '22222222-0000-4000-8000-000000000015', '00000000-0000-4000-8000-000000000005',
 (CURRENT_DATE + 11) + TIME '18:00', (CURRENT_DATE + 11) + TIME '21:00'),

('33333333-0000-4000-8000-000000000017', 'Encontro de Egressos',
 'Reencontro de ex-alunos e networking com estudantes atuais.',
 'NO_ALLOCATIONS', NULL, '00000000-0000-4000-8000-000000000005',
 (CURRENT_DATE + 30) + TIME '18:00', (CURRENT_DATE + 30) + TIME '22:00'),

('33333333-0000-4000-8000-000000000018', 'Aula Aberta de Astronomia',
 'Observação guiada e palestra sobre o céu da estação.',
 'ACTIVE', '22222222-0000-4000-8000-000000000016', '00000000-0000-4000-8000-000000000005',
 (CURRENT_DATE + 5) + TIME '19:00', (CURRENT_DATE + 5) + TIME '20:30'),

-- João Souza -----------------------------------------------------------
('33333333-0000-4000-8000-000000000019', 'Estudo em Grupo para Cálculo',
 'Revisão em grupo para a prova de Cálculo.',
 'ACTIVE', '22222222-0000-4000-8000-000000000017', '00000000-0000-4000-8000-000000000006',
 (CURRENT_DATE + 1) + TIME '16:00', (CURRENT_DATE + 1) + TIME '18:00'),

('33333333-0000-4000-8000-000000000020', 'Ensaio de Apresentação de TCC',
 'Ensaio aberto para receber feedback antes da banca.',
 'PENDING', '22222222-0000-4000-8000-000000000018', '00000000-0000-4000-8000-000000000006',
 (CURRENT_DATE + 7) + TIME '09:00', (CURRENT_DATE + 7) + TIME '11:00'),

('33333333-0000-4000-8000-000000000021', 'Café com Código',
 'Encontro informal para programar e trocar experiências.',
 'NO_ALLOCATIONS', NULL, '00000000-0000-4000-8000-000000000006',
 (CURRENT_DATE + 13) + TIME '15:00', (CURRENT_DATE + 13) + TIME '17:00'),

-- Larissa Mendes -------------------------------------------------------
('33333333-0000-4000-8000-000000000022', 'Campeonato de Jogos de Tabuleiro',
 'Torneio aberto com mesas de vários jogos.',
 'ACTIVE', '22222222-0000-4000-8000-000000000019', '00000000-0000-4000-8000-000000000007',
 (CURRENT_DATE + 14) + TIME '10:00', (CURRENT_DATE + 14) + TIME '16:00'),

('33333333-0000-4000-8000-000000000023', 'Roda de Conversa sobre Mercado de Trabalho',
 'Bate-papo com profissionais da área.',
 'CANCELED', '22222222-0000-4000-8000-000000000020', '00000000-0000-4000-8000-000000000007',
 (CURRENT_DATE + 6) + TIME '14:00', (CURRENT_DATE + 6) + TIME '17:00'),

-- Pedro Henrique -------------------------------------------------------
('33333333-0000-4000-8000-000000000024', 'Exposição de Fotografia Universitária',
 'Mostra de fotografias produzidas por estudantes.',
 'PENDING', '22222222-0000-4000-8000-000000000021', '00000000-0000-4000-8000-000000000008',
 (CURRENT_DATE + 16) + TIME '09:00', (CURRENT_DATE + 16) + TIME '18:00'),

-- CACOMP ---------------------------------------------------------------
('33333333-0000-4000-8000-000000000025', 'Hackathon CACOMP',
 'Maratona de programação de um dia com premiação.',
 'ACTIVE', '22222222-0000-4000-8000-000000000022', '00000000-0000-4000-8000-000000000009',
 (CURRENT_DATE + 21) + TIME '08:00', (CURRENT_DATE + 21) + TIME '20:00'),

('33333333-0000-4000-8000-000000000026', 'Calourada de Computação',
 'Recepção dos calouros com apresentações e atividades.',
 'PENDING', '22222222-0000-4000-8000-000000000023', '00000000-0000-4000-8000-000000000009',
 (CURRENT_DATE + 17) + TIME '14:00', (CURRENT_DATE + 17) + TIME '18:00'),

('33333333-0000-4000-8000-000000000027', 'Palestra: Carreira em Tecnologia',
 'Profissionais de mercado falam sobre trajetórias na área.',
 'NO_ALLOCATIONS', NULL, '00000000-0000-4000-8000-000000000009',
 (CURRENT_DATE + 2) + TIME '18:30', (CURRENT_DATE + 2) + TIME '20:30'),

-- Empresa Júnior Tech --------------------------------------------------
('33333333-0000-4000-8000-000000000028', 'Dia da Empresa Júnior',
 'Apresentação de cases e serviços das empresas juniores.',
 'ACTIVE', '22222222-0000-4000-8000-000000000024', '00000000-0000-4000-8000-000000000010',
 (CURRENT_DATE + 19) + TIME '09:00', (CURRENT_DATE + 19) + TIME '17:00'),

('33333333-0000-4000-8000-000000000029', 'Workshop de Vendas',
 'Técnicas de prospecção e negociação para empresas juniores.',
 'SUSPENDED', NULL, '00000000-0000-4000-8000-000000000010',
 (CURRENT_DATE + 23) + TIME '14:00', (CURRENT_DATE + 23) + TIME '17:00'),

('33333333-0000-4000-8000-000000000030', 'Feira de Empreendedorismo',
 'Estandes de projetos e startups da comunidade universitária.',
 'ACTIVE', '22222222-0000-4000-8000-000000000026', '00000000-0000-4000-8000-000000000010',
 (CURRENT_DATE - 30) + TIME '09:00', (CURRENT_DATE - 30) + TIME '17:00')
ON CONFLICT (id) DO NOTHING;


-- ---------------------------------------------------------------------
-- REDE SOCIAL: PUBLICAÇÕES
-- Apenas eventos ACTIVE (alocação aprovada) e futuros; no máximo uma por evento.
-- ---------------------------------------------------------------------
INSERT INTO PUBLICATIONS (id, event_id, title, description, photo_url, created_at) VALUES
('44444444-0000-4000-8000-000000000001', '33333333-0000-4000-8000-000000000001',
 'Semana de Engenharia de Software: inscrições abertas!',
 'Um dia inteiro de palestras e mesas-redondas no Auditório do CTC. Traga suas dúvidas!',
 NULL, now() - interval '2 days'),
('44444444-0000-4000-8000-000000000002', '33333333-0000-4000-8000-000000000002',
 'Workshop prático de Docker e Kubernetes',
 'Vagas limitadas ao laboratório. Leve seu notebook com Docker instalado.',
 NULL, now() - interval '1 day'),
('44444444-0000-4000-8000-000000000003', '33333333-0000-4000-8000-000000000009',
 'Congresso de Automação Industrial 2026',
 'Três dias de palestras, minicursos e exposição de empresas parceiras.',
 NULL, now() - interval '3 days'),
('44444444-0000-4000-8000-000000000004', '33333333-0000-4000-8000-000000000018',
 'Venha observar o céu com a gente',
 'Observação guiada com telescópios e palestra sobre as constelações da estação.',
 NULL, now() - interval '5 hours'),
('44444444-0000-4000-8000-000000000005', '33333333-0000-4000-8000-000000000025',
 'Hackathon CACOMP: monte seu time!',
 'Maratona de programação de um dia com premiação para os três primeiros lugares.',
 NULL, now() - interval '30 minutes')
ON CONFLICT (id) DO NOTHING;


-- ---------------------------------------------------------------------
-- REDE SOCIAL: INSCRIÇÕES
-- (mensagens não são semeadas: o conteúdo depende da chave do pgcrypto
--  configurada em aloca.security.message-encryption-key)
-- ---------------------------------------------------------------------
INSERT INTO REGISTRATIONS (id, event_id, user_id, registered_at) VALUES
-- João Souza
('55555555-0000-4000-8000-000000000001', '33333333-0000-4000-8000-000000000001', '00000000-0000-4000-8000-000000000006', now() - interval '1 day'),
('55555555-0000-4000-8000-000000000002', '33333333-0000-4000-8000-000000000025', '00000000-0000-4000-8000-000000000006', now() - interval '20 minutes'),
-- Larissa Mendes
('55555555-0000-4000-8000-000000000003', '33333333-0000-4000-8000-000000000001', '00000000-0000-4000-8000-000000000007', now() - interval '1 day'),
('55555555-0000-4000-8000-000000000004', '33333333-0000-4000-8000-000000000009', '00000000-0000-4000-8000-000000000007', now() - interval '2 days'),
-- Pedro Henrique
('55555555-0000-4000-8000-000000000005', '33333333-0000-4000-8000-000000000018', '00000000-0000-4000-8000-000000000008', now() - interval '3 hours'),
('55555555-0000-4000-8000-000000000006', '33333333-0000-4000-8000-000000000025', '00000000-0000-4000-8000-000000000008', now() - interval '10 minutes')
ON CONFLICT (id) DO NOTHING;
