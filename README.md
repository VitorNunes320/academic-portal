# Academic Portal

[![CI](https://github.com/VitorNunes320/academic-portal/actions/workflows/ci.yml/badge.svg)](https://github.com/VitorNunes320/academic-portal/actions/workflows/ci.yml)

Full-stack academic management web application built with Java 21, Spring Boot 3, Angular 18, and PostgreSQL 16. It covers student and professor registration, course catalog and enrollment management with seat capacity rules, grade tracking, an academic KPI dashboard, and stateless JWT authentication with role-based access control (RBAC).

## Architecture

```mermaid
flowchart LR
    Web["Angular 18 + Material (nginx :4200)"] -->|/api & /uploads| Api["Spring Boot 3 API (Java 21 :8080)"]
    Api --> Db[("PostgreSQL 16")]
    Api --> Uploads["Volume /data/uploads"]
    Web -.->|Postal code lookup| ViaCEP["ViaCEP API"]
```

## Key features

- Stateless JWT authentication with access tokens, refresh tokens, and RBAC (`ADMIN`, `PROFESSOR`, `STUDENT`).
- Academic dashboard displaying active students, professors, courses, enrollments, average occupancy rate, and overall average grade.
- Course and enrollment management with backend business rules: duplicate enrollment prevention, seat capacity enforcement, grade updates (0 to 10), and seat release when dropping an enrollment.
- Student, professor, and multi-address management using JPA `JOINED` inheritance, soft delete, and restore (`/restore`).
- Debounced search in Angular backed by dynamic JPA Specifications in Spring Data.
- Student profile photo upload with content-type validation, 5 MB limit, UUID filenames, and safe cleanup of replaced files after persistence.
- Automatic Brazilian postal code (CEP) lookup via ViaCEP alongside input masks for CEP, phone numbers, and BRL salaries.
- Versioned database migrations with Flyway, Hibernate schema validation (`ddl-auto: validate`), JPA auditing (`createdAt` / `updatedAt`), and Spring Boot Actuator health checks.

## Tech stack

Backend (`/backend`):
- Java 21 (LTS) and Spring Boot 3.3.5 (Web, Data JPA, Validation, Security, Actuator)
- Flyway + PostgreSQL 16 (Docker/production) + H2 in PostgreSQL mode (local dev and fast tests)
- JWT via JJWT 0.12.6 and BCrypt password hashing
- OpenAPI 3 / Swagger UI (`springdoc-openapi`) with Bearer token support and full endpoint documentation
- JUnit 5, Mockito, AssertJ, MockMvc, and Testcontainers (PostgreSQL)

Frontend (`/frontend`):
- Angular 18 (standalone components, signals, lazy routing)
- Angular Material, Reactive Forms, and RxJS
- HTTP interceptors for JWT injection (with automatic 401 refresh) and global RFC 7807 error handling
- Karma + Jasmine (`ChromeHeadless`) and nginx reverse proxy

Infrastructure and CI:
- Docker and Docker Compose with chained health checks (`db` -> `backend` -> `frontend`)
- GitHub Actions running unit tests, MockMvc integration tests, Testcontainers against PostgreSQL 16, Angular production build, and frontend unit specs

## Running the project

### With Docker Compose (recommended)

Copy the environment template if you want to customize database or security variables:

```bash
cp .env.example .env
docker compose up --build
```

Available services:

| Service | URL |
| --- | --- |
| Frontend | http://localhost:4200 |
| Backend API | http://localhost:8080/api/v1 |
| Swagger UI | http://localhost:8080/swagger-ui.html |
| Health check | http://localhost:8080/actuator/health |

Stop containers and remove volumes:

```bash
docker compose down -v
```

### Demo accounts

Outside the `test` profile, Flyway seeds sample professors, students, courses, and enrollments, and the application creates three demo accounts. The default access code is controlled by `DEMO_ACCESS_CODE` (see `.env.example`), and the login screen provides quick-fill buttons for each role:

| Role | Email | Permissions |
| --- | --- | --- |
| `ADMIN` | `admin@academicportal.edu.br` | Full access, including professors, soft delete, and restore |
| `PROFESSOR` | `professor@academicportal.edu.br` | Manage courses, students, enrollments, and grades |
| `STUDENT` | `student@academicportal.edu.br` | Read dashboard, courses, students, and enrollments |

### Local development without Docker

Backend (requires Java 21):

```bash
cd backend
./mvnw spring-boot:run
```

Frontend (requires Node 20+):

```bash
cd frontend
npm ci
npm start
```

## Testing

Backend unit and MockMvc integration tests:

```bash
cd backend
./mvnw test
```

Backend integration tests against real PostgreSQL via Testcontainers (requires Docker):

```bash
cd backend
./mvnw test -Ppostgres-it
```

Frontend unit tests (Karma + ChromeHeadless):

```bash
cd frontend
npm run test:ci
```

## API overview

Base path: `/api/v1`

| Method | Path | Description |
| --- | --- | --- |
| POST | `/auth/login` | Authenticate and issue access + refresh tokens |
| POST | `/auth/register` | Register a new `STUDENT` account |
| POST | `/auth/refresh` | Exchange a valid refresh token for a new token pair |
| GET | `/auth/me` | Return the currently authenticated user profile |
| GET | `/dashboard/summary` | Academic KPIs and course occupancy overview |
| GET / POST | `/students` | Paginated list with `?search=` filter / create student |
| GET / PUT / DELETE | `/students/{id}` | Retrieve, update, or soft-delete a student |
| POST | `/students/{id}/restore` | Restore a disabled student |
| POST / DELETE | `/students/{id}/photo` | Upload or remove a student profile photo (multipart) |
| GET / POST / PUT / DELETE | `/professors` | Manage professors (write access restricted to `ADMIN`) |
| GET / POST / PUT / DELETE | `/courses` | Manage courses with live seat and occupancy metrics |
| GET / POST | `/enrollments` | List and create enrollments with capacity and duplicate checks |
| PATCH | `/enrollments/{id}/grade` | Assign grade (0 to 10) and update enrollment status |
| DELETE | `/enrollments/{id}` | Drop an enrollment and free the course seat |
| GET / POST / PUT / DELETE | `/persons/{personId}/addresses` | Manage addresses linked to a student or professor |

## Technical decisions

- Database schema is managed exclusively by Flyway (`V1__initial_schema.sql` and `db/seed/V2__seed_data.sql`), paired with `ddl-auto: validate` so JPA mappings stay strictly aligned with SQL migrations.
- `JWT_SECRET` is never committed to the repository. When omitted in local development, `JwtService` generates an ephemeral HS256 signing key in memory.
- Errors follow RFC 7807 (`ProblemDetail`) via `@RestControllerAdvice`, including dedicated 401 and 403 JSON handlers in Spring Security.
- DTOs use Java `record` types with Bean Validation and explicit mapping methods.
- Integration tests are split by profile: a fast H2 (PostgreSQL compatibility mode) suite for local iteration, plus a Testcontainers suite targeting `postgres:16-alpine` in CI.
