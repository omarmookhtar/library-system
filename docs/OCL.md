# OCL Constraints

Seven constraints on the class diagram, with the place where each one is enforced in the code.
The class names, attribute names and operation names are the same as in `docs/diagrams/04-class.puml`.

```ocl
-- 1) catalog-service, Book (Mazen)
context Book
inv validCopies: self.copiesAvailable >= 0 and self.copiesAvailable <= self.totalCopies

-- 2) catalog-service, BookService (Mazen)
context BookService::create(request : BookRequest)
pre positiveCopies: request.totalCopies >= 1
post copiesAvailableSet: self.copiesAvailable = request.totalCopies

-- 3) borrowing-service, Borrowing (Hassan)
context Borrowing
inv validDates: self.dueDate > self.borrowDate and (self.returnDate.oclIsUndefined() or self.returnDate >= self.borrowDate)

-- 4) borrowing-service, BorrowingService (Hassan)
context BorrowingService::borrow(memberId : Long, bookId : Long)
pre limitNotReached: Borrowing.allInstances()->select(b | b.memberId = memberId and (b.status = BorrowingStatus::ACTIVE or b.status = BorrowingStatus::OVERDUE))->size() < 3
pre noUnpaidFines: Fine.allInstances()->select(f | f.memberId = memberId and f.status = FineStatus::UNPAID)->isEmpty()
post oneCopyTaken: Book.allInstances()->any(b | b.id = bookId).copiesAvailable = Book.allInstances()->any(b | b.id = bookId).copiesAvailable@pre - 1

-- 5) borrowing-service, BorrowingService (Hassan)
context BorrowingService::renew(id : Long)
pre canRenew: let b : Borrowing = Borrowing.allInstances()->any(x | x.id = id) in
              b.renewed = false and b.status <> BorrowingStatus::RETURNED and b.dueDate >= today

-- 6) fines-service, Fine (Emad)
context Fine
inv positiveAmount: self.amount >= 0 and self.amount = 5 * self.daysLate

-- 7) fines-service, FineService (Emad)
context FineService::pay(fineId : Long)
pre notPaid: Fine.allInstances()->any(f | f.id = fineId).status = FineStatus::UNPAID
post paidNow: Fine.allInstances()->any(f | f.id = fineId).status = FineStatus::PAID

-- 8) user-service, User (Omar)
context User
inv validEmail: self.email.matches('^[^@]+@[^@]+\\.[a-z]{2,}$')
inv hashedPassword: self.password.startsWith('$2a$') or self.password.startsWith('$2b$')

-- 9) user-service, UserService (Omar)
context UserService::changeRole(id : Long, role : Role)
pre notSelf: id <> UserContext.userId()
post roleChanged: User.allInstances()->any(u | u.id = id).role = role
```

## Where each constraint is enforced

| # | Constraint | Type | Enforced in the code | Database / annotation |
|---|---|---|---|---|
| 1 | `Book.inv validCopies` | inv | `BookService.decreaseAvailable` and `increaseAvailable` throw `409` when the value would leave the range; `update` recomputes `copiesAvailable` | `@Column(nullable = false)`; `BookRequest.totalCopies` has `@Min(1)` |
| 2 | `BookService::create` pre/post | pre/post | `create` sets `copiesAvailable = totalCopies` and refuses `totalCopies < 1` | `@Min(1)` on `BookRequest.totalCopies` → `400` |
| 3 | `Borrowing.inv validDates` | inv | `borrow` builds `dueDate = borrowDate + 14 days`; `returnBook` only sets `returnDate = today` on an open borrowing | both columns are `nullable = false` (returnDate is nullable by design) |
| 4 | `BorrowingService::borrow` pre/post | pre/post | `countByMemberIdAndStatusIn(...) >= 3` → `409`; `finesClient.unpaidTotal(...) > 0` → `409`; the copy is taken with `catalogClient.decrease(...)` after the row is saved | unique business check in the service, no DB trigger |
| 5 | `BorrowingService::renew` pre | pre | `renew` refuses when `renewed = true`, status `RETURNED`, or `today > dueDate` → `409` | — |
| 6 | `Fine.inv positiveAmount` | inv | `FineService.calculate` computes `5.00 × daysLate`; `daysLate` is validated with `@Min(1)` | `amount numeric(10,2)`, `daysLate` int |
| 7 | `FineService::pay` pre/post | pre/post | `pay` throws `409` when `status = PAID`, otherwise sets `PAID` and `paidAt` | `status` stored as `varchar(20)` |
| 8 | `User.inv validEmail` / `hashedPassword` | inv | `@Email` on `RegisterRequest`; `AuthService.register` always stores `encoder.encode(password)` (BCrypt) | `email unique`, `password varchar(255)` |
| 9 | `UserService::changeRole` pre/post | pre | `changeRole` throws `403` when `id` equals `UserContext.userId()`; `delete` does the same | — |

Notes for the discussion:
- `@pre` in constraint 4 means the value before the call: the copy count goes down by exactly one.
- `Borrowing.allInstances()` is the borrowing table in `borrowing_db`; `Fine.allInstances()` is the fine table in `fines_db`.
  The two live in different services, so constraint 4 reads the fines through the Feign endpoint
  `GET /internal/fines/member/{id}/unpaid-total` instead of a join.
- `today` is `LocalDate.now()` on the server.
