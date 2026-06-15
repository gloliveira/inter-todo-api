-- Dados de exemplo para o banco H2
-- Este arquivo é executado automaticamente após a criação das tabelas

INSERT INTO tasks (title, description, status, due_date, created_at, updated_at) 
VALUES ('Implementar autenticacao', 'Adicionar JWT e OAuth2 a API', 'PENDING', '2024-12-31 18:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO tasks (title, description, status, due_date, created_at, updated_at) 
VALUES ('Documentar API', 'Criar documentacao Swagger/OpenAPI', 'IN_PROGRESS', '2024-12-25 18:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO tasks (title, description, status, due_date, created_at, updated_at) 
VALUES ('Testes unitarios', 'Aumentar cobertura de testes para 90%', 'COMPLETED', '2024-06-10 18:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO tasks (title, description, status, due_date, created_at, updated_at) 
VALUES ('Otimizar queries', 'Adicionar indices e melhorar performance', 'PENDING', NULL, CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);

INSERT INTO tasks (title, description, status, due_date, created_at, updated_at) 
VALUES ('Deploy em producao', 'Configurar CI/CD e fazer deploy', 'IN_PROGRESS', '2024-12-20 18:00:00', CURRENT_TIMESTAMP, CURRENT_TIMESTAMP);
