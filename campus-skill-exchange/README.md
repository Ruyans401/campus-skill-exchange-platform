# Campus Skill Exchange Platform

A full-stack peer-to-peer learning platform where students list skills they can
teach and skills they want to learn, get matched, schedule sessions, chat in
real time, rate each other, earn points on a leaderboard, and receive PDF
certificates for completed sessions.

## Tech Stack

| Layer     | Technology |
|-----------|------------|
| Frontend  | React 18, Vite, Tailwind CSS, Axios, React Router, Chart.js, STOMP/SockJS |
| Backend   | Java 17, Spring Boot 3.3 (Web, Data JPA, Security, WebSocket, Validation, Mail) |
| Database  | MySQL 8 |
| Auth      | JWT (access + refresh tokens), BCrypt password hashing |
| Real-time | WebSocket over STOMP (chat + live notifications) |
| PDF       | iText (certificate generation) |
| Docs      | springdoc-openapi (Swagger UI) |

## Architecture

Layered / MVC backend:

```
Controller  →  Service (interface + impl)  →  Repository (Spring Data JPA)  →  MySQL
     ↑               ↑
   DTOs         MapStruct mappers (Entity ↔ DTO)
```

- **Entities** (`entity/`): 13 tables — `User`, `StudentProfile`, `Skill`,
  `UserSkill`, `CourseRequest`, `Session`, `ChatMessage`, `Notification`,
  `Rating`, `Certificate`, `Leaderboard`, `AuditLog`, `RefreshToken` — all
  extending a shared `BaseEntity` (id + created/updated timestamps).
- **Security**: stateless JWT auth. `JwtAuthenticationFilter` validates the
  bearer token on every request; `SecurityConfig` wires role-based access
  (`/admin/**` requires `ROLE_ADMIN`). WebSocket `CONNECT` frames are
  authenticated the same way via `WebSocketAuthInterceptor`.
- **Business rules of note**:
  - A course request can only be accepted/rejected by the teacher, and only
    while `PENDING`.
  - Sessions can only be scheduled once a request is `ACCEPTED`.
  - Completing a session awards leaderboard points (15 to the teacher, 5 to
    the learner) and unlocks certificate generation for both participants.
  - Ratings are limited to one per (session, rater) pair and only between the
    two actual session participants.

Frontend is a standard React SPA: `api/` holds one Axios module per backend
resource, `context/AuthContext` holds the session, `hooks/useWebSocket`
manages the live STOMP connection, and pages are grouped by feature under
`pages/`.

## Project Structure

```
campus-skill-exchange/
├── backend/     Spring Boot API (Maven)
├── frontend/    React app (Vite)
└── docker-compose.yml
```

## Running Locally

### Option A — Docker Compose (recommended)

```bash
docker compose up --build
```

This starts MySQL, the backend on `:8080`, and the frontend on `:3000`.

### Option B — Manual

**Backend**

```bash
cd backend
# create a MySQL 8 database named skill_exchange_db, or let ddl-auto: update create it
export DB_USERNAME=root DB_PASSWORD=yourpassword JWT_SECRET=change-me
mvn spring-boot:run
```

API is served at `http://localhost:8080/api`, Swagger UI at
`http://localhost:8080/api/swagger-ui.html`.

**Frontend**

```bash
cd frontend
cp .env.example .env   # adjust API base URL if needed
npm install
npm run dev
```

App runs at `http://localhost:3000`.

## Environment Variables

See `backend/src/main/resources/application.yml` for the full list. Key ones:

- `DB_USERNAME` / `DB_PASSWORD` — MySQL credentials
- `JWT_SECRET` — HMAC signing key for tokens (override the default in production)
- `MAIL_USERNAME` / `MAIL_PASSWORD` — SMTP credentials, if email features are enabled

## API Overview

All endpoints are prefixed with `/api`. Highlights:

| Resource | Base path | Notes |
|---|---|---|
| Auth | `/auth` | register, login, refresh, logout, change-password |
| Users | `/users` | profile, student profile, search, admin listing |
| Skills | `/skills` | catalog CRUD, add/remove personal skills, teacher matching |
| Requests | `/requests` | create, accept/reject/cancel, incoming/outgoing lists |
| Sessions | `/sessions` | schedule, update, complete, cancel |
| Chat | `/chat` | REST history + `/app/chat.send` STOMP destination |
| Notifications | `/notifications` | list, mark read |
| Ratings | `/ratings` | post-session peer ratings |
| Certificates | `/certificates` | generate + download PDF |
| Leaderboard | `/leaderboard` | top rankings, personal standing |
| Admin | `/admin` | audit log oversight (ADMIN role only) |

Full request/response contracts are documented via Swagger UI once the
backend is running.

## Database

`spring.jpa.hibernate.ddl-auto=update` will create/update the schema
automatically on startup against `skill_exchange_db`. For a from-scratch ER
diagram, see `docs/ER-DIAGRAM.md`.

## Deployment

See `docs/DEPLOYMENT.md` for a walkthrough of deploying with Docker Compose
on a single VM, plus notes on swapping in a managed MySQL instance and a
horizontally-scaled WebSocket broker.
