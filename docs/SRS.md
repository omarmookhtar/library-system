# SRS

# Software Requirements Specification — Library Management System

## 1. Introduction

### 1.1 Purpose

This document describes what the Library Management System must do: who uses it, what each role can do,
the functional and non-functional requirements, and the main use cases. It is the reference for the design
(`docs/diagrams/`), the code (one folder per service) and the tests (`docs/postman/`).

### 1.2 Scope

The system manages the daily work of a university library: the book catalog, the members, borrowing and
returning books, late fines, and the reports the library management needs. It is built as a Spring Boot
microservices system: four business services behind one API Gateway, with a React frontend that talks only
to the gateway.

Out of scope: buying books from suppliers, paying fines online (fines are paid at the desk and only marked
as paid in the system), printing barcodes, and email/SMS notifications.

### 1.3 Definitions

| Term | Meaning |
| --- | --- |
| Member | A student or staff member who borrows books (`MEMBER` role). |
| Librarian | Library staff: manages books, registers borrowings and returns, marks fines as paid (`LIBRARIAN`). |
| Admin | System administrator: manages users and roles, deletes books, sees the dashboard (`ADMIN`). |
| Borrowing | One loan of one copy of one book to one member, from `borrowDate` to `dueDate`. |
| Active borrowing | A borrowing that is not returned yet (status `ACTIVE` or `OVERDUE`). |
| Fine | Money owed for late return: 5 EGP for every day after `dueDate`. |
| JWT | JSON Web Token: the signed token the user gets at login and sends with every request. |

### 1.4 Actors

| Actor | Description |
| --- | --- |
| Member | Registers himself, searches books, borrows, renews. A member does not return books himself: the librarian registers the return, sees his own borrowings and fines. |
| Librarian | Everything a member can do, plus book management, registering borrowings for a member, registering returns, managing fines, and the overdue report. |
| Admin | Everything a librarian can do, plus deleting books, managing users and roles, and the dashboard (summary + popular books). |
| Other services | `borrowing-service` and `fines-service` call each other through internal endpoints (`/internal/**`), which are not reachable from outside. |

### 1.5 References

- IEEE Std 830-1998, Recommended Practice for Software Requirements Specifications.
- SW2 project guidelines (course document) and the SW2 lectures (design patterns, AOP, OCL).
- Project files: `docs/CONTRACT.md` (API contract), `docs/OCL.md`, `docs/diagrams/`, `docs/postman/`.

### 1.6 Overview of this document

Section 2 describes the product in general. Section 3 lists the functional requirements per service, section 4 the
business rules, section 5 the non-functional requirements, section 6 the external interfaces, section 7 the use cases,
section 8 links requirements to use cases and tests, and section 9 holds the glossary and the document history.

## 2. Overall description

### 2.1 Product perspective

The system is a new, self-contained web application. Four Spring Boot business services (`user-service`, `catalog-service`,
`borrowing-service`, `fines-service`) are registered in one Eureka server and reached only through one API Gateway
(port 8085). Each service has its own PostgreSQL database. A React (Vite) single-page frontend calls the gateway only.
See `docs/diagrams/architecture.png`.

Architecture

![Architecture](architecture.jpg)

### 2.2 Product functions

- Account registration, login with JWT, and role management.
- Book catalog: add, update, delete, search, availability.
- Borrowing: borrow, renew once, return, overdue detection.
- Fines: automatic calculation at return, payment marking, reports.
- Admin dashboard: fines summary, overdue report, popular books.

### 2.3 User characteristics

| User | Technical level | Use |
| --- | --- | --- |
| Member | Basic web user | Search, borrow, renew, see own loans and fines |
| Librarian | Basic web user, daily use | Manage books, register borrowings/returns, mark fines paid |
| Admin | Higher, system owner | Manage users and roles, dashboard |

### 2.4 Constraints

- Spring Boot microservices with Eureka and an API Gateway, as the course project requires.
- Authentication is by JWT verified at the gateway only.
- The system runs locally with Docker Compose; the gateway is mapped to host port 8085.
- Fines are not paid online (cash at the desk, marked as paid by staff).

### 2.5 Assumptions and dependencies

- Docker, Docker Compose and a browser are available on the machine that runs the demo.
- PostgreSQL 16 is started by Docker Compose.
- Members have a registered account; one librarian handles the return at the desk.
- Services depend on each other: `borrowing-service` needs `user-service`, `catalog-service` and `fines-service` to be up to borrow.

## 3. Functional requirements

### 3.1 Users and authentication (user-service)

- **FR-01** A visitor can register with name, email and password; the new account always gets the `MEMBER` role.
- **FR-02** A registered user can log in with email and password and receives a JWT that contains the user id and role and expires after 24 hours.
- **FR-03** A logged-in user can read his own profile (`GET /api/users/me`).
- **FR-04** An admin can list all users, and an admin or a librarian can read one user.
- **FR-05** An admin can change the role of any other user to `ADMIN`, `LIBRARIAN` or `MEMBER`.
- **FR-06** An admin can delete another user.
- **FR-07** An admin cannot change his own role and cannot delete himself.

### 3.2 Book catalog (catalog-service)

- **FR-08** Any logged-in user can list and search books by title, author and category (all filters optional).
- **FR-09** Any logged-in user can read one book with its availability.
- **FR-10** An admin or librarian can add a book with ISBN, title, author, category, total copies and price.
- **FR-11** An admin or librarian can update a book; the number of borrowed copies is preserved when `totalCopies` changes.
- **FR-12** An admin can delete a book that has no borrowed copies.
- **FR-13** The system refuses a second book with the same ISBN.
- **FR-14** `borrowing-service` can take a copy (`decrease`) and give it back (`increase`) through internal endpoints.

### 3.3 Borrowing (borrowing-service)

- **FR-15** A member can borrow a book for himself; a librarian can borrow a book for a given member.
- **FR-16** The borrowing period is 14 days from the borrow date.
- **FR-17** A member can renew his own borrowing once, for 7 more days, only if it is not late.
- **FR-18** A librarian or admin can register the return of a book; the return date is today and the copy becomes available again.
- **FR-19** A member can see his own borrowings; an admin or librarian can see all borrowings and filter them by status.
- **FR-20** The system marks a borrowing `OVERDUE` when its due date has passed and it is not returned.
- **FR-21** `fines-service` can read the overdue borrowings through an internal endpoint, and the borrowing counts per book for the popular-books report.

### 3.4 Fines and reports (fines-service)

- **FR-22** When a late book is returned, a fine is created: 5 EGP for every late day.
- **FR-23** A member can see his own fines and the unpaid total.
- **FR-24** An admin or librarian can list fines and filter them by status.
- **FR-25** An admin or librarian can mark an unpaid fine as paid; a paid fine cannot be paid again.
- **FR-26** An admin or librarian can see the overdue report (borrowing id, member, book, due date, late days).
- **FR-27** An admin can see the most borrowed books and a summary of fines and late borrowings.

### 3.5 Frontend

- **FR-28** The user can log in and register from the web pages.
- **FR-29** The pages shown depend on the role; a member never sees the management pages, and the gateway refuses those calls anyway.
- **FR-30** Every screen shows the backend error message (validation errors field by field) instead of a generic failure.

## 4. Business rules

| Id | Rule | Where it is enforced |
| --- | --- | --- |
| BR-1 | A member has at most 3 active borrowings. | `BorrowingService.borrow` (count + 409) |
| BR-2 | No borrowing when `copiesAvailable = 0`. | `BorrowingService.borrow` + `BookService.decreaseAvailable` |
| BR-3 | No borrowing while the member has unpaid fines. | `BorrowingService.borrow` (Feign to fines-service) |
| BR-4 | 14 days, one renewal of 7 days, no renewal when late. | `BorrowingService.borrow` / `renew` |
| BR-5 | A member cannot borrow the same book twice while it is not returned. | `BorrowingService.borrow` (exists query + 409) |
| BR-6 | 5 EGP per late day, calculated at return. | `FineService.calculate` |
| BR-7 | A fine can be paid once. | `FineService.pay` (409) |
| BR-8 | ISBN is unique. | `BookService.create/update` + unique column |
| BR-9 | A book with borrowed copies cannot be deleted. | `BookService.delete` (409) |
| BR-10 | `0 <= copiesAvailable <= totalCopies`. | `BookService` checks + `@Min` on the request |
| BR-11 | Email is unique; password is BCrypt with at least 8 characters. | `AuthService.register` + `@Size(min=8)` |
| BR-12 | An admin cannot change his own role or delete himself. | `UserService.changeRole/delete` (403) |

## 5. Non-functional requirements

### 5.1 Performance

- **NFR-01** Login answers in less than 2 seconds on a normal laptop (measured locally: about 0.2 s for the login call through the gateway).

### 5.2 Security

- **NFR-02** Passwords are stored hashed with BCrypt; no endpoint ever returns the password field.
- **NFR-03** The JWT is verified in one place only (the gateway). Services trust `X-User-Id` / `X-User-Role`, and the gateway removes those headers from every request that comes from outside, so a client cannot fake them.

### 5.3 Reliability and availability

- **NFR-08** A failing dependent service does not corrupt data: the borrowing row is removed when the catalog call fails.
- **NFR-05** Each service has its own database; no service reads another service’s tables.

### 5.4 Maintainability and consistency

- **NFR-04** Every service returns the same error shape: `{"status", "message", "errors", "timestamp"}`.
- **NFR-09** Every service call is logged with its duration, and every successful endpoint call is audited with the user id and role (AOP).

### 5.5 Usability and documentation

- **NFR-06** Every endpoint is documented in Swagger UI with a summary, an example and its status codes.
- **NFR-10** The frontend is a single-page app that calls only the gateway (`http://localhost:8085`).

### 5.6 Portability and deployment

- **NFR-07** The whole system starts with one command: `docker compose up --build`.

## 6. External interface requirements

### 6.1 User interfaces

A React single-page app with these pages: Login, Register, Profile, Books and Book form, My borrowings, Borrowings,
My fines, Fines, Users, Reports. The menu depends on the role. Errors from the backend are shown on the screen.

### 6.2 Software interfaces

- REST/JSON over HTTP between the frontend and the gateway; the endpoint list is in `docs/CONTRACT.md`.
- Service-to-service calls with OpenFeign on `/internal/**` endpoints, resolved by name through Eureka (`lb://service-name`).
- JDBC to PostgreSQL 16, one database per service.
- Swagger UI (`/swagger-ui.html`) on every service.

### 6.3 Communication interfaces

HTTP on: gateway 8085, Eureka 8761, user-service 8081, catalog-service 8082, borrowing-service 8083, fines-service 8084.
The token is sent as `Authorization: Bearer <JWT>`.

## 7. Use cases

Use case diagram

![Use case diagram](usecase.png)

### UC-1 Borrow a book

- **Actor:** Member (or Librarian for a member).
- **Preconditions:** The user is logged in with a valid token; the book exists.
- **Main flow:** 1. The member opens the book list and chooses a book. 2. The frontend sends `POST /api/borrowings {bookId}`. 3. The gateway checks the token and the role. 4. borrowing-service checks the member, the unpaid fines, the 3-borrowing limit, the availability and the duplicate. 5. It saves the borrowing with a due date 14 days later and takes one copy from the catalog. 6. The system answers `201` with the borrowing.
- **Alternative flows:** A1 unpaid fines → `409` “Member has unpaid fines”. A2 three active borrowings → `409` limit reached. A3 no copy free → `409` no copies available. A4 same book not returned → `409` duplicate. A5 catalog-service down → the borrowing row is removed and the client gets `503`.

### UC-2 Return a book

- **Actor:** Librarian or Admin.
- **Preconditions:** The borrowing exists and is not returned.
- **Main flow:** 1. The librarian finds the borrowing. 2. `POST /api/borrowings/{id}/return`. 3. borrowing-service sets the return date and the status `RETURNED`, gives the copy back to the catalog, and if the return is late asks fines-service to create the fine. 4. The answer shows the late days and the fine amount.
- **Alternative flows:** A1 already returned → `409`. A2 no late days → no fine is created.

### UC-3 Manage books

- **Actor:** Librarian (add/edit), Admin (add/edit/delete).
- **Preconditions:** Logged in with the right role.
- **Main flow:** 1. The librarian opens the book form. 2. Sends `POST /api/books` or `PUT /api/books/{id}`. 3. The service validates the request, checks the ISBN, saves and answers `201` / `200`.
- **Alternative flows:** A1 ISBN already used → `409`. A2 invalid data (empty title, copies < 1, negative price) → `400` with the field errors. A3 delete while copies are borrowed → `409`.

### UC-4 Pay a fine

- **Actor:** Librarian or Admin.
- **Preconditions:** The fine exists and is `UNPAID`.
- **Main flow:** 1. The librarian filters fines by `UNPAID`. 2. Clicks “mark paid” → `POST /api/fines/{id}/pay`. 3. The fine becomes `PAID` with `paidAt = now`.
- **Alternative flows:** A1 the fine is already paid → `409`.

### UC-5 See the dashboard

- **Actor:** Admin.
- **Preconditions:** Logged in as `ADMIN`.
- **Main flow:** 1. The admin opens the reports page. 2. The page loads `GET /api/reports/summary`, `/overdue` and `/popular-books`. 3. fines-service aggregates the fines and asks borrowing-service for the late borrowings and the borrowing counts.
- **Alternative flows:** A1 borrowing-service is down → the reports page shows the error message and the rest of the system keeps working.

### UC-6 Register and log in

- **Actor:** Visitor / any user.
- **Preconditions:** For register, the email is not used yet.
- **Main flow:** 1. The visitor sends name, email and password to `POST /api/auth/register` (role `MEMBER`). 2. The user logs in with `POST /api/auth/login`. 3. The service checks the BCrypt hash and returns a JWT (user id, role, 24 hours). 4. The frontend stores the token and shows the pages of the role.
- **Alternative flows:** A1 email already used → `409`. A2 invalid data (password shorter than 8) → `400`. A3 wrong password → `401`.

### UC-7 Renew a borrowing

- **Actor:** Member.
- **Preconditions:** The borrowing belongs to the member, is `ACTIVE` and was not renewed before.
- **Main flow:** 1. The member opens “My borrowings” and presses Renew. 2. `PATCH /api/borrowings/{id}/renew`. 3. The due date moves 7 days and the borrowing is marked as renewed.
- **Alternative flows:** A1 already renewed → `409`. A2 the borrowing is late → `409`. A3 the borrowing is not his → `403`.

## 8. Traceability

| Requirement | Use case | Business rule | Test (Postman folder / end-to-end check) |
| --- | --- | --- | --- |
| FR-01, FR-02, FR-03 | UC-6 | BR-11 | user-service: register, login, me |
| FR-04 to FR-07 | - | BR-12 | user-service: list, role change, delete |
| FR-08 to FR-13 | UC-3 | BR-8, BR-9, BR-10 | catalog-service: search, create, update, delete |
| FR-14 | UC-1, UC-2 | BR-2 | catalog internal increase/decrease (via borrow/return) |
| FR-15, FR-16 | UC-1 | BR-1 to BR-5 | borrowing-service: borrow (valid and 409 cases) |
| FR-17 | UC-7 | BR-4 | borrowing-service: renew |
| FR-18 | UC-2 | BR-6 | borrowing-service: return |
| FR-19, FR-20, FR-21 | UC-1, UC-2 | - | borrowing-service: list, overdue |
| FR-22 | UC-2 | BR-6 | end-to-end: return a late loan creates a fine (5 EGP x late days) |
| FR-23 to FR-25 | UC-4 | BR-7 | fines-service: list, pay, pay twice (409) |
| FR-26, FR-27 | UC-5 | - | fines-service: reports |
| FR-28 to FR-30 | UC-1 to UC-7 | - | manual run of the frontend (see screenshots in `REPORT.md`) |
| NFR-03 | - | - | gateway security folder (401, 403) |