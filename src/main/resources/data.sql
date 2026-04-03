-- ============================================================
-- Carga inicial para testes de paginação, filtros e status
-- ============================================================

-- Usuários
INSERT INTO usuarios (id, nome, email) VALUES
('a1b2c3d4-0001-4000-8000-000000000001', 'Ana Silva',     'ana.silva@email.com'),
('a1b2c3d4-0002-4000-8000-000000000002', 'Carlos Souza',  'carlos.souza@email.com'),
('a1b2c3d4-0003-4000-8000-000000000003', 'Beatriz Lima',  'beatriz.lima@email.com');

-- Tarefas da Ana (6 tarefas – mix de status)
INSERT INTO tarefas (id, titulo, descricao, status, data_criacao, data_conclusao, usuario_id) VALUES
('b1b2c3d4-0001-4000-8000-000000000001', 'Configurar ambiente local',      'Instalar JDK 21, Maven e Docker',            'CONCLUIDA',    '2026-03-20 08:00:00', '2026-03-20 17:30:00', 'a1b2c3d4-0001-4000-8000-000000000001'),
('b1b2c3d4-0002-4000-8000-000000000002', 'Criar entidades JPA',            'Modelar Usuario, Tarefa e Subtarefa',         'CONCLUIDA',    '2026-03-21 09:00:00', '2026-03-21 16:00:00', 'a1b2c3d4-0001-4000-8000-000000000001'),
('b1b2c3d4-0003-4000-8000-000000000003', 'Implementar CRUD de usuários',   'Endpoints POST e GET para /usuarios',         'EM_ANDAMENTO', '2026-03-22 10:00:00', NULL,                  'a1b2c3d4-0001-4000-8000-000000000001'),
('b1b2c3d4-0004-4000-8000-000000000004', 'Implementar CRUD de tarefas',    'Endpoints POST, GET e PATCH para /tarefas',   'EM_ANDAMENTO', '2026-03-23 10:00:00', NULL,                  'a1b2c3d4-0001-4000-8000-000000000001'),
('b1b2c3d4-0005-4000-8000-000000000005', 'Configurar Swagger UI',          'Integrar springdoc-openapi',                  'PENDENTE',     '2026-03-24 08:00:00', NULL,                  'a1b2c3d4-0001-4000-8000-000000000001'),
('b1b2c3d4-0006-4000-8000-000000000006', 'Escrever testes unitários',      'Cobertura mínima de 80% com JaCoCo',          'PENDENTE',     '2026-03-25 08:00:00', NULL,                  'a1b2c3d4-0001-4000-8000-000000000001');

-- Tarefas do Carlos (5 tarefas)
INSERT INTO tarefas (id, titulo, descricao, status, data_criacao, data_conclusao, usuario_id) VALUES
('b1b2c3d4-0007-4000-8000-000000000007', 'Criar Dockerfile',               'Multi-stage build com JDK 21',                'CONCLUIDA',    '2026-03-20 09:00:00', '2026-03-21 12:00:00', 'a1b2c3d4-0002-4000-8000-000000000002'),
('b1b2c3d4-0008-4000-8000-000000000008', 'Configurar docker-compose',      'Subir app + banco com um comando',            'EM_ANDAMENTO', '2026-03-22 09:00:00', NULL,                  'a1b2c3d4-0002-4000-8000-000000000002'),
('b1b2c3d4-0009-4000-8000-000000000009', 'Pipeline CI/CD',                 'GitHub Actions para build e testes',           'PENDENTE',     '2026-03-23 09:00:00', NULL,                  'a1b2c3d4-0002-4000-8000-000000000002'),
('b1b2c3d4-0010-4000-8000-000000000010', 'Monitoramento com Actuator',     'Configurar health check e métricas',           'PENDENTE',     '2026-03-24 09:00:00', NULL,                  'a1b2c3d4-0002-4000-8000-000000000002'),
('b1b2c3d4-0011-4000-8000-000000000011', 'Documentar API no README',       'Incluir exemplos e endpoints',                 'PENDENTE',     '2026-03-25 09:00:00', NULL,                  'a1b2c3d4-0002-4000-8000-000000000002');

-- Tarefas da Beatriz (4 tarefas)
INSERT INTO tarefas (id, titulo, descricao, status, data_criacao, data_conclusao, usuario_id) VALUES
('b1b2c3d4-0012-4000-8000-000000000012', 'Definir regras de negócio',      'Documentar validações e restrições',           'CONCLUIDA',    '2026-03-20 10:00:00', '2026-03-20 18:00:00', 'a1b2c3d4-0003-4000-8000-000000000003'),
('b1b2c3d4-0013-4000-8000-000000000013', 'Implementar Bean Validation',    'Annotations @NotBlank, @Email, @NotNull',     'EM_ANDAMENTO', '2026-03-22 10:00:00', NULL,                  'a1b2c3d4-0003-4000-8000-000000000003'),
('b1b2c3d4-0014-4000-8000-000000000014', 'Tratamento global de exceções',  'GlobalExceptionHandler + DTOs de erro',        'PENDENTE',     '2026-03-23 10:00:00', NULL,                  'a1b2c3d4-0003-4000-8000-000000000003'),
('b1b2c3d4-0015-4000-8000-000000000015', 'Testes de integração',           'TestRestTemplate para todos endpoints',        'PENDENTE',     '2026-03-24 10:00:00', NULL,                  'a1b2c3d4-0003-4000-8000-000000000003');

-- Subtarefas (vinculadas a tarefas EM_ANDAMENTO e PENDENTE)
INSERT INTO subtarefas (id, titulo, descricao, status, data_criacao, data_conclusao, tarefa_id) VALUES
-- Subtarefas da tarefa "Implementar CRUD de usuários" (Ana)
('c1b2c3d4-0001-4000-8000-000000000001', 'Criar UsuarioService',           'Interface + implementação',                   'CONCLUIDA',    '2026-03-22 10:30:00', '2026-03-22 14:00:00', 'b1b2c3d4-0003-4000-8000-000000000003'),
('c1b2c3d4-0002-4000-8000-000000000002', 'Criar UsuarioController',        'Implementar endpoints REST',                  'EM_ANDAMENTO', '2026-03-22 14:00:00', NULL,                  'b1b2c3d4-0003-4000-8000-000000000003'),
('c1b2c3d4-0003-4000-8000-000000000003', 'Validar e-mail único',           'Lançar 409 se já existir',                    'PENDENTE',     '2026-03-22 14:30:00', NULL,                  'b1b2c3d4-0003-4000-8000-000000000003'),

-- Subtarefas da tarefa "Implementar CRUD de tarefas" (Ana)
('c1b2c3d4-0004-4000-8000-000000000004', 'Criar TarefaService',            'Lógica de filtros e paginação',               'CONCLUIDA',    '2026-03-23 10:30:00', '2026-03-23 15:00:00', 'b1b2c3d4-0004-4000-8000-000000000004'),
('c1b2c3d4-0005-4000-8000-000000000005', 'Regra de conclusão',             'Bloquear se subtarefas pendentes',            'EM_ANDAMENTO', '2026-03-23 15:00:00', NULL,                  'b1b2c3d4-0004-4000-8000-000000000004'),

-- Subtarefas da tarefa "Configurar docker-compose" (Carlos)
('c1b2c3d4-0006-4000-8000-000000000006', 'Definir serviço da aplicação',   'Porta 8080, healthcheck',                     'CONCLUIDA',    '2026-03-22 09:30:00', '2026-03-22 11:00:00', 'b1b2c3d4-0008-4000-8000-000000000008'),
('c1b2c3d4-0007-4000-8000-000000000007', 'Configurar variáveis de ambiente', 'SPRING_PROFILES_ACTIVE, DB_URL',            'PENDENTE',     '2026-03-22 11:00:00', NULL,                  'b1b2c3d4-0008-4000-8000-000000000008'),

-- Subtarefas da tarefa "Implementar Bean Validation" (Beatriz)
('c1b2c3d4-0008-4000-8000-000000000008', 'Validar UsuarioRequest',         '@NotBlank nome, @Email email',                'CONCLUIDA',    '2026-03-22 10:30:00', '2026-03-22 12:00:00', 'b1b2c3d4-0013-4000-8000-000000000013'),
('c1b2c3d4-0009-4000-8000-000000000009', 'Validar TarefaRequest',          '@NotBlank titulo, @NotNull usuarioId',        'EM_ANDAMENTO', '2026-03-22 12:00:00', NULL,                  'b1b2c3d4-0013-4000-8000-000000000013'),
('c1b2c3d4-0010-4000-8000-000000000010', 'Validar SubtarefaRequest',       '@NotBlank titulo',                            'PENDENTE',     '2026-03-22 12:30:00', NULL,                  'b1b2c3d4-0013-4000-8000-000000000013');
