-- Seed professors
INSERT INTO person (id, name, phone_number, email_address, status) VALUES
    (1, 'Dr. Ricardo Mendes', '(11) 98765-1100', 'ricardo.mendes@academicportal.edu.br', 'ACTIVE'),
    (2, 'Dra. Fernanda Costa', '(11) 98765-2200', 'fernanda.costa@academicportal.edu.br', 'ACTIVE'),
    (3, 'Prof. Eduardo Almeida', '(21) 99123-3300', 'eduardo.almeida@academicportal.edu.br', 'ACTIVE');

INSERT INTO professor (id, salary) VALUES
    (1, 14500.00),
    (2, 16200.00),
    (3, 12800.00);

-- Seed students
INSERT INTO person (id, name, phone_number, email_address, status) VALUES
    (4, 'Ana Beatriz Oliveira', '(11) 99412-0001', 'ana.oliveira@aluno.academicportal.edu.br', 'ACTIVE'),
    (5, 'Lucas Gabriel Santos', '(11) 99412-0002', 'lucas.santos@aluno.academicportal.edu.br', 'ACTIVE'),
    (6, 'Mariana Ferreira Lima', '(21) 98234-0003', 'mariana.lima@aluno.academicportal.edu.br', 'ACTIVE'),
    (7, 'Pedro Henrique Souza', '(31) 97345-0004', 'pedro.souza@aluno.academicportal.edu.br', 'ACTIVE'),
    (8, 'Juliana Rocha Pereira', '(11) 96456-0005', 'juliana.pereira@aluno.academicportal.edu.br', 'ACTIVE'),
    (9, 'Rafael Martins Silva', '(41) 95567-0006', 'rafael.silva@aluno.academicportal.edu.br', 'DISABLE');

INSERT INTO student (id, student_number, photo) VALUES
    (4, '2026-CS-001', NULL),
    (5, '2026-CS-002', NULL),
    (6, '2026-ES-003', NULL),
    (7, '2026-ES-004', NULL),
    (8, '2026-SI-005', NULL),
    (9, '2025-CS-099', NULL);

-- Seed addresses
INSERT INTO address (street, city, state, zip_code, country, person_id) VALUES
    ('Av. Paulista, 1578', 'São Paulo', 'SP', '01310-200', 'Brasil', 1),
    ('Rua Oscar Freire, 420', 'São Paulo', 'SP', '01426-000', 'Brasil', 2),
    ('Rua Visconde de Pirajá, 350', 'Rio de Janeiro', 'RJ', '22410-003', 'Brasil', 3),
    ('Rua Augusta, 1020', 'São Paulo', 'SP', '01304-001', 'Brasil', 4),
    ('Av. Brigadeiro Faria Lima, 2100', 'São Paulo', 'SP', '01451-000', 'Brasil', 5),
    ('Av. Atlântica, 1702', 'Rio de Janeiro', 'RJ', '22021-001', 'Brasil', 6);

-- Seed courses
INSERT INTO course (id, code, title, description, credits, max_capacity, semester, status, professor_id) VALUES
    (1, 'CS-301', 'Arquitetura de Software Moderna', 'Design modular, Clean Architecture, DDD, mensageria e resiliência em sistemas distribuídos.', 4, 30, '2026.2', 'ACTIVE', 1),
    (2, 'CS-204', 'Banco de Dados Avançado', 'Modelagem relacional, índices, tuning de consultas PostgreSQL, transações e migrations.', 4, 25, '2026.2', 'ACTIVE', 2),
    (3, 'ES-410', 'Engenharia de Frontend com Angular', 'Standalone components, Signals, RxJS, acessibilidade, testes e performance web.', 4, 20, '2026.2', 'ACTIVE', 3),
    (4, 'SI-215', 'Segurança em Aplicações Web', 'OWASP Top 10, OAuth2, JWT, criptografia aplicada e hardening de APIs REST.', 2, 15, '2026.2', 'ACTIVE', 1);

-- Seed enrollments
INSERT INTO enrollment (student_id, course_id, status, grade) VALUES
    (4, 1, 'ENROLLED', 9.20),
    (5, 1, 'ENROLLED', 8.50),
    (6, 1, 'ENROLLED', 9.75),
    (4, 2, 'COMPLETED', 9.00),
    (7, 2, 'ENROLLED', 7.80),
    (5, 3, 'ENROLLED', 8.90),
    (8, 3, 'ENROLLED', 9.40),
    (6, 4, 'ENROLLED', 8.60);

-- Advance identity sequences for both H2 and PostgreSQL compatibility
ALTER TABLE person ALTER COLUMN id RESTART WITH 100;
ALTER TABLE course ALTER COLUMN id RESTART WITH 100;
