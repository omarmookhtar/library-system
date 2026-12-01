# Software Engineering-2 — Final Report
## Library Management System (Spring Boot microservices)

### Cover sheet

| | |
|---|---|
| Faculty | Computers & Artificial Intelligence, Capital University |
| Course | Software Engineering-2 (SW2) |
| Project | Library Management System |
| Team number | ___(fill in)___ |
| Team size | 7 |

| # | Name | Student ID | Part |
|---|---|---|---|
| 1 | Omar Ahmed | ___(fill in)___ | Team leader, backend: eureka, gateway, security, user-service, docker, integration |
| 2 | Hassan | ___(fill in)___ | Backend: borrowing-service |
| 3 | Emad | ___(fill in)___ | Backend: fines-service + AOP for the whole project |
| 4 | Mazen | ___(fill in)___ | Backend: catalog-service |
| 5 | Ali | ___(fill in)___ | Frontend lead: base app, auth, borrowing pages |
| 6 | Yahya | ___(fill in)___ | Frontend: catalog and users pages |
| 7 | Seif | ___(fill in)___ | Frontend: fines/reports pages, Postman collection, testing |

## 1. The idea

A university library needs to track books, members, loans and late fines. The business rules are what make
the project more than a CRUD exercise: a member can hold at most three books, cannot borrow with unpaid
fines, cannot take the same book twice, gets 14 days and one renewal, and pays 5 EGP per late day.

The system is split into four business services, one Eureka server and one API Gateway, with a React
frontend. Every service owns its database; nothing reads another service's tables.

## 2. Architecture

![architecture](diagrams/architecture.png)

| Layer | Component | Port | Responsibility |
|---|---|---|---|
| Edge | api-gateway | 8085 | single entry point, JWT verification, role matrix, header injection |
| Registry | eureka-server | 8761 | service discovery (`lb://user-service` instead of host:port) |
| Business | user-service | 8081 | accounts, roles, login, JWT issuing |
| Business | catalog-service | 8082 | books, copies, availability |
| Business | borrowing-service | 8083 | loans, renewals, returns; calls the other three |
| Business | fines-service | 8084 | fines, payments, reports; calls borrowing-service |
| Data | PostgreSQL 16 | 5432 | four separate databases |
| UI | frontend (React + Vite) | 5173 | pages per role, calls only the gateway |

Why the JWT is checked in the gateway: one place to verify the signature and one place to hold the role
matrix. The services only read `X-User-Id` and `X-User-Role`, and the gateway deletes those two headers
from every incoming request, so a client cannot pretend to be an admin by sending them.

Why `lb://` instead of a fixed host and port: the gateway and the Feign clients ask Eureka for the current
instance. In Docker the containers get new IPs on every start, and a fixed address would break; with
`lb://` and `@FeignClient(name = "catalog-service")` the address is looked up at call time.

### Request path (borrowing a book)

![sequence](diagrams/sequence-borrow.png)

The full decision tree is in `diagrams/activity-borrow.png`, and the return + fine path in
`diagrams/sequence-return.png`.

## 3. Services and endpoints

All endpoints are called through the gateway. `/internal/**` endpoints exist only for service-to-service
calls and are never routed by the gateway.

### user-service (8081)
| Method | Path | Role |
|---|---|---|
| POST | /api/auth/register | public (creates MEMBER) |
| POST | /api/auth/login | public |
| GET | /api/users/me | any logged-in user |
| GET | /api/users | ADMIN, LIBRARIAN |
| GET | /api/users/{id} | ADMIN, LIBRARIAN |
| PATCH | /api/users/{id}/role | ADMIN |
| DELETE | /api/users/{id} | ADMIN |
| GET | /internal/users/{id} | internal (Feign) |

### catalog-service (8082)
| Method | Path | Role |
|---|---|---|
| GET | /api/books?title=&author=&category= | any logged-in user |
| GET | /api/books/{id} | any logged-in user |
| POST | /api/books | ADMIN, LIBRARIAN |
| PUT | /api/books/{id} | ADMIN, LIBRARIAN |
| DELETE | /api/books/{id} | ADMIN |
| GET | /internal/books/{id} | internal |
| POST | /internal/books/{id}/decrease | internal |
| POST | /internal/books/{id}/increase | internal |

### borrowing-service (8083)
| Method | Path | Role |
|---|---|---|
| POST | /api/borrowings | MEMBER (self), LIBRARIAN/ADMIN (for a member) |
| POST | /api/borrowings/{id}/return | LIBRARIAN, ADMIN |
| PATCH | /api/borrowings/{id}/renew | MEMBER |
| GET | /api/borrowings/my | MEMBER |
| GET | /api/borrowings?status= | ADMIN, LIBRARIAN |
| GET | /api/borrowings/{id} | ADMIN, LIBRARIAN |
| GET | /internal/borrowings/overdue | internal |
| GET | /internal/borrowings/popular-books | internal (added for the report, see §9) |

### fines-service (8084)
| Method | Path | Role |
|---|---|---|
| GET | /api/fines/my | MEMBER |
| GET | /api/fines?status= | ADMIN, LIBRARIAN |
| POST | /api/fines/{id}/pay | LIBRARIAN, ADMIN |
| GET | /api/reports/overdue | ADMIN, LIBRARIAN |
| GET | /api/reports/popular-books | ADMIN |
| GET | /api/reports/summary | ADMIN |
| POST | /internal/fines/calculate | internal |
| GET | /internal/fines/member/{memberId}/unpaid-total | internal |

## 4. Data model

![erd](diagrams/erd.png)

Each table lives in its own database: `users` in `user_db`, `books` in `catalog_db`, `borrowings` in
`borrowing_db`, `fines` in `fines_db`. The foreign keys across services are logical: `borrowings.member_id`
points to a user that borrowing-service reads through Feign, and `fines.borrowing_id` points to a borrowing
that fines-service never reads directly.

## 5. Aspects (AOP)

Three aspects are copied into all four business services (`<service>/src/main/java/com/library/<svc>/aspects/`).
They were written once in fines-service and then copied, as agreed in the team plan.

| Aspect | Advice | Pointcut | What it does |
|---|---|---|---|
| LoggingAspect | `@Around` | `execution(* com.library.<svc>.service..*(..))` | measures every service call and logs `[Class] method(..) took N ms` |
| LoggingAspect | `@Around` | `@annotation(com.library.<svc>.aspects.LogExecutionTime)` | same timing, but only on the methods we marked with our own annotation |
| AuditAspect | `@AfterReturning` | `execution(* com.library.<svc>.controller..*(..))` | logs `user=<id> role=<ROLE> action=<method> args=[...]` for every successful endpoint call |
| ErrorAspect | `@AfterThrowing` | `execution(* com.library.<svc>.service..*(..))` | logs the business errors (409, 404, 403) that the service throws |

Reading the pointcuts: `execution(` is the join point kind (method execution), `*` is any return type,
`com.library.<svc>.service..` means the package and all sub-packages, `*(..)` is any method with any
arguments. `@annotation(...)` matches only the methods that carry our annotation.

Real lines from the local run (borrowing-service log):

```
[BorrowingService] BorrowingService.myBorrowings() took 9 ms
AUDIT : user=3 role=MEMBER action=BorrowingController.my() args=[]
[BorrowingService] BorrowingService.popularBooks(..) took 51 ms
```

## 6. OCL constraints

Seven constraints (invariants, pre and post conditions) with the place each one is enforced: see
`docs/OCL.md`. Summary:

| Constraint | Type | Enforced in |
|---|---|---|
| `Book.inv validCopies` | inv | `BookService.decreaseAvailable/increaseAvailable/update` + `@Min` |
| `BookService::create` pre/post | pre/post | `BookService.create` + `@Min(1)` on `BookRequest` |
| `Borrowing.inv validDates` | inv | `BorrowingService.borrow/returnBook` |
| `BorrowingService::borrow` pre/post | pre/post | `BorrowingService.borrow` (count, fines Feign, `decrease`) |
| `BorrowingService::renew` pre | pre | `BorrowingService.renew` |
| `Fine.inv positiveAmount` | inv | `FineService.calculate` + `@Min(1)` on `daysLate` |
| `FineService::pay` pre/post | pre/post | `FineService.pay` |
| `User.inv validEmail/hashedPassword` | inv | `@Email`, `AuthService.register` (BCrypt) |
| `UserService::changeRole` pre | pre | `UserService.changeRole/delete` |

## 7. Diagrams

All diagrams are PlantUML sources in `docs/diagrams/` with rendered PNGs next to them. The class names,
attributes, methods and endpoints in the diagrams are the same as in the code.

| Diagram | File |
|---|---|
| Use case | `diagrams/01-usecase.puml` / `.png` |
| Architecture (services, gateway, Eureka, databases, ports) | `diagrams/02-architecture.puml` / `.png` |
| ERD | `diagrams/03-erd.puml` / `.png` |
| Class | `diagrams/04-class.puml` / `.png` |
| Sequence — borrow | `diagrams/05-sequence-borrow.puml` / `.png` |
| Sequence — return + fine | `diagrams/06-sequence-return.puml` / `.png` |
| Activity — borrow | `diagrams/07-activity-borrow.puml` / `.png` |

## 8. Testing

- **Postman:** `docs/postman/Library-System.postman_collection.json`, 35 requests in 7 folders (one folder per
  service plus gateway security). Variables `{{baseUrl}}` and `{{token}}`; the login requests save the token
  automatically. Each endpoint has a valid example and an invalid one (400, 401, 403, 404, 409).
- **Local end-to-end run:** the whole system was started against PostgreSQL 16 and driven through the gateway
  with a script (`docs/evidence/`). 34 checks covering login, catalog, all borrowing rules, the fine
  calculation, payment, the reports and the gateway security passed.
- **Swagger UI:** every service answers on `/swagger-ui.html`; every endpoint has a summary, an example body
  and its status codes.

## 9. Notes and known limits

- `GET /internal/borrowings/popular-books` was added to the contract for the popular-books report, so that
  fines-service gets the borrowing counts from the service that owns them (Fines → Borrowing, as in the
  contract's call graph). The contract file has a change log entry.
- A borrowing becomes `OVERDUE` the next time it is read (list, my, get). There is no scheduler, so the
  status in the database is correct as of the last read.
- The fine is created when the book is returned, as the rules say. A book that is never returned produces no
  fine until it comes back; the overdue report shows it meanwhile.
- The gateway is the only place that verifies the JWT. If somebody calls a service port directly, the
  service trusts the `X-User-*` headers; in Docker the service ports are published only for debugging, and
  the production setup would keep them on the internal network.
- The two services do not share a transaction. When the catalog call fails after the borrowing row is saved,
  borrowing-service deletes the row itself; this compensation is written in `BorrowingService.borrow`.

## 10. Who did what

| Member | Code | Documents |
|---|---|---|
| Omar | eureka-server, api-gateway (JWT filter, role matrix), user-service, docker-compose, integration, frontend build check | Architecture diagram, SRS §1–2, README, final report, 2 OCL on User |
| Hassan | borrowing-service (BR-1..BR-5, three Feign clients, compensation on catalog failure) | Sequence diagram (borrow), activity diagram, 2 OCL on Borrowing |
| Emad | fines-service (fines, payments, reports) and the three aspects copied to every service | Class diagram, OCL collection, pointcut explanation |
| Mazen | catalog-service (BR-8..BR-10, search, internal decrease/increase) | ERD, 1 OCL on Book |
| Ali | frontend base (axios instance, AuthContext, ProtectedRoute, Layout), login/register, borrowing pages | UI screenshots |
| Yahya | catalog pages, users pages | Use case diagram, SRS FR for Users and Catalog |
| Seif | fines and reports pages, Postman collection, end-to-end testing | Postman collection, SRS FR for Borrowing/Fines + NFR |
