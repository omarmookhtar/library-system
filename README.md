# library-system

Library Management System — SW2 project — Spring Boot 3 microservices with a React frontend.

## Services and ports

| Service | Eureka name | Port | Database | Swagger |
|---|---|---|---|---|
| Eureka Server | eureka-server | 8761 | — | http://localhost:8761 |
| API Gateway | api-gateway | 8085 | — | — |
| User | user-service | 8081 | user_db | http://localhost:8081/swagger-ui.html |
| Book Catalog | catalog-service | 8082 | catalog_db | http://localhost:8082/swagger-ui.html |
| Borrowing | borrowing-service | 8083 | borrowing_db | http://localhost:8083/swagger-ui.html |
| Fines / Reports | fines-service | 8084 | fines_db | http://localhost:8084/swagger-ui.html |
| Frontend | — | 5173 | — | — |

Roles: `ADMIN`, `LIBRARIAN`, `MEMBER`. The frontend and Postman talk to **the gateway (8085) only**.

## Run everything with Docker

```
docker compose up --build
```

- Eureka dashboard: http://localhost:8761 (all five services should be UP after about a minute)
- API Gateway: http://localhost:8085
- Frontend: http://localhost:5173 after `cd frontend && npm install && npm run dev`

Test accounts (created automatically by user-service on first start):

| Role | Email | Password |
|---|---|---|
| ADMIN | admin@library.com | Admin@123 |
| LIBRARIAN | librarian@library.com | Librarian@123 |
| MEMBER | member@library.com | Member@123 |

Quick check:

```
curl -X POST http://localhost:8085/api/auth/login \
  -H "Content-Type: application/json" \
  -d '{"email":"admin@library.com","password":"Admin@123"}'
```

## Run without Docker (IntelliJ)

1. `docker compose up -d postgres`
2. Start `eureka-server`, then `api-gateway`, then the four services (each has its own port and database in `application.yml`).
3. `cd frontend && npm install && npm run dev`

Versions (same for everyone, see `docs/SETUP.md`): Java 17, Spring Boot 3.3.5, Spring Cloud 2023.0.3, springdoc-openapi 2.6.0, PostgreSQL 16, Node 18+.

## Project layout

```
api-gateway/        JWT filter + route table + the role matrix (SecurityConfig)
eureka-server/      service registry
user-service/       register, login, users, roles
catalog-service/    books, copies, internal decrease/increase
borrowing-service/  borrow, renew, return + Feign clients to user, catalog and fines
fines-service/      fines, payments, reports + the AOP aspects
service-template/   the copy-paste starting point we gave the team
frontend/           React + Vite pages (calls the gateway)
docs/               CONTRACT, SETUP, SRS, OCL, diagrams, Postman, report, team files
docker/             init-db.sql (creates the four databases)
```

## Documentation

- `docs/CONTRACT.md` — the agreement between the team: ports, endpoints, roles, business rules.
- `docs/SRS.md` — requirements (IEEE 830 structure), business rules, use cases.
- `docs/OCL.md` — the OCL constraints and where each one is enforced.
- `docs/diagrams/` — PlantUML sources and rendered PNGs (use case, ERD, class, two sequence, activity, architecture).
- `docs/postman/Library-System.postman_collection.json` — all endpoints, valid and invalid examples.
- `docs/REPORT.md` — the final report (architecture, endpoints, aspects, OCL, who did what).
- `docs/evidence/` — the logs and the registry dump from the local run.

## AOP

Every business service has the same three aspects in `aspects/`:
`LoggingAspect` (`@Around` on the service package and on `@LogExecutionTime`), `AuditAspect`
(`@AfterReturning` on the controllers, logs the user id and role) and `ErrorAspect` (`@AfterThrowing`).

## Team

See `docs/team/` for each member's part, and `docs/REPORT.md` for the final split of work.
