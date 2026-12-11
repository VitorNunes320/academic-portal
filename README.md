# Academic Portal

[![CI](https://github.com/VitorNunes320/academic-portal/actions/workflows/ci.yml/badge.svg)](https://github.com/VitorNunes320/academic-portal/actions/workflows/ci.yml)

Aplicação full stack para gestão acadêmica construída com Java 21, Spring Boot 3, Angular 18 e PostgreSQL 16. O sistema cobre cadastro de estudantes e professores, gestão de turmas e matrículas com controle de vagas, lançamento de notas, dashboard de indicadores e autenticação stateless via JWT com controle de acesso por perfil (RBAC).

## Arquitetura

```mermaid
flowchart LR
    Web["Angular 18 + Material (nginx :4200)"] -->|/api & /uploads| Api["Spring Boot 3 API (Java 21 :8080)"]
    Api --> Db[("PostgreSQL 16")]
    Api --> Uploads["Volume /data/uploads"]
    Web -.->|Consulta CEP| ViaCEP["ViaCEP API"]
```

## Funcionalidades principais

- Autenticação JWT com access token, refresh token e perfis de acesso (`ADMIN`, `PROFESSOR`, `STUDENT`).
- Dashboard acadêmico com indicadores de estudantes ativos, professores, turmas, matrículas, ocupação média e média geral de notas.
- Gestão de turmas e matrículas com regras de negócio no backend: bloqueio de matrícula duplicada, limite de capacidade por turma, lançamento de notas (0 a 10) e liberação de vaga ao trancar matrícula.
- Cadastro de estudantes, professores e múltiplos endereços com herança JPA (`JOINED`), soft delete e restauração (`/restore`).
- Busca com debounce no frontend e filtros dinâmicos via JPA Specifications no backend.
- Upload de foto de estudantes com validação de content-type, limite de 5 MB, nomes em UUID e remoção do arquivo anterior após persistência.
- Preenchimento automático de endereço via ViaCEP no formulário com máscara de CEP, telefone e salário em BRL.
- Migrations versionadas com Flyway, schema validado pelo Hibernate (`ddl-auto: validate`), auditoria (`createdAt` / `updatedAt`) e healthchecks via Spring Boot Actuator.

## Stack

Backend (`/backend`):
- Java 21 (LTS) e Spring Boot 3.3.5 (Web, Data JPA, Validation, Security, Actuator)
- Flyway + PostgreSQL 16 (produção/Docker) + H2 em modo PostgreSQL (desenvolvimento/testes rápidos)
- JWT com JJWT 0.12.6 e senhas com BCrypt
- OpenAPI 3 / Swagger UI (`springdoc-openapi`) com autenticação Bearer configurada
- JUnit 5, Mockito, AssertJ, MockMvc e Testcontainers (PostgreSQL)

Frontend (`/frontend`):
- Angular 18 (standalone components, signals e lazy routing)
- Angular Material + Reactive Forms + RxJS
- HTTP interceptors para token JWT (com refresh automático em 401) e tratamento global de erros em RFC 7807
- Karma + Jasmine (ChromeHeadless) e nginx como proxy reverso

Infra e CI:
- Docker e Docker Compose com healthchecks encadeados (`db` -> `backend` -> `frontend`)
- GitHub Actions executando testes unitários, MockMvc, Testcontainers com PostgreSQL real, build de produção do Angular e testes do frontend

## Como executar

### Com Docker Compose (recomendado)

Copie o arquivo de exemplo se quiser customizar variáveis de ambiente:

```bash
cp .env.example .env
docker compose up --build
```

Serviços disponíveis:

| Serviço | Endereço |
| --- | --- |
| Frontend | http://localhost:4200 |
| Backend API | http://localhost:8080/api/v1 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Healthcheck | http://localhost:8080/actuator/health |

Para parar e remover volumes:

```bash
docker compose down -v
```

### Contas de demonstração

Ao subir fora do perfil `test`, a aplicação cria dados iniciais via Flyway (professores, estudantes, turmas e matrículas) e três contas demo na tela de login. O código de acesso padrão é controlado pela variável `DEMO_ACCESS_CODE` (veja `.env.example`), e a tela de login também oferece botões de acesso rápido para cada perfil:

| Perfil | E-mail | Permissões |
| --- | --- | --- |
| `ADMIN` | `admin@academicportal.edu.br` | Acesso total (inclui professores, soft delete e restauração) |
| `PROFESSOR` | `professor@academicportal.edu.br` | Gestão de turmas, estudantes, matrículas e notas |
| `STUDENT` | `student@academicportal.edu.br` | Consulta de dashboard, turmas, estudantes e matrículas |

### Execução local sem Docker

Backend (requer Java 21):

```bash
cd backend
./mvnw spring-boot:run
```

Frontend (requer Node 20+):

```bash
cd frontend
npm ci
npm start
```

## Testes

Backend (unitários + integração MockMvc):

```bash
cd backend
./mvnw test
```

Backend com PostgreSQL real via Testcontainers (requer Docker):

```bash
cd backend
./mvnw test -Ppostgres-it
```

Frontend (Karma + ChromeHeadless):

```bash
cd frontend
npm run test:ci
```

## Principais endpoints

Base: `/api/v1`

| Método | Rota | Descrição |
| --- | --- | --- |
| POST | `/auth/login` | Autentica e retorna access + refresh token |
| POST | `/auth/register` | Cria conta de estudante |
| POST | `/auth/refresh` | Renova tokens via refresh token |
| GET | `/auth/me` | Perfil do usuário autenticado |
| GET | `/dashboard/summary` | KPIs acadêmicos e ocupação das turmas |
| GET / POST | `/students` | Lista paginada com filtro `?search=` / cria estudante |
| GET / PUT / DELETE | `/students/{id}` | Detalhe, atualização e soft delete |
| POST | `/students/{id}/restore` | Restaura estudante desabilitado |
| POST / DELETE | `/students/{id}/photo` | Upload e remoção de foto (multipart) |
| GET / POST / PUT / DELETE | `/professors` | Gestão de professores (escrita restrita a `ADMIN`) |
| GET / POST / PUT / DELETE | `/courses` | Gestão de turmas com cálculo de vagas e ocupação |
| GET / POST | `/enrollments` | Lista e cria matrículas validando capacidade e duplicidade |
| PATCH | `/enrollments/{id}/grade` | Lança nota (0 a 10) e atualiza status |
| DELETE | `/enrollments/{id}` | Tranca matrícula e libera a vaga na turma |
| GET / POST / PUT / DELETE | `/persons/{personId}/addresses` | Endereços vinculados a uma pessoa |

## Decisões técnicas

- Schema gerenciado exclusivamente por Flyway (`V1__initial_schema.sql` e `db/seed/V2__seed_data.sql`), com `ddl-auto: validate` para garantir alinhamento entre entidades JPA e banco.
- `JWT_SECRET` nunca é versionado no repositório: quando ausente em ambiente local, o `JwtService` gera uma chave HS256 efêmera em memória.
- Erros padronizados em RFC 7807 (`ProblemDetail`) via `@RestControllerAdvice` e handlers dedicados para 401/403 no Spring Security.
- DTOs modelados como Java `record` com Bean Validation e mapeamento explícito.
- Testes de integração separados por perfil: suíte rápida em H2 (modo PostgreSQL) no fluxo local e suíte Testcontainers contra `postgres:16-alpine` no CI.
