package com.library.borrowing.service;


import com.library.borrowing.aspects.LogExecutionTime;

import com.library.borrowing.client.CatalogClient;

import com.library.borrowing.client.FinesClient;

import com.library.borrowing.client.UserClient;

import com.library.borrowing.client.dto.BookDto;

import com.library.borrowing.client.dto.CalculateFineRequest;

import com.library.borrowing.client.dto.FineDto;

import com.library.borrowing.client.dto.UnpaidTotalResponse;

import com.library.borrowing.common.ApiException;

import com.library.borrowing.common.UserContext;

import com.library.borrowing.dto.BorrowRequest;

import com.library.borrowing.dto.BorrowingResponse;

import com.library.borrowing.dto.PopularBookResponse;

import com.library.borrowing.entity.Borrowing;

import com.library.borrowing.entity.BorrowingStatus;

import com.library.borrowing.repository.BorrowingRepository;

import java.math.BigDecimal;

import java.time.LocalDate;

import java.time.temporal.ChronoUnit;

import java.util.ArrayList;

import java.util.List;

import org.springframework.stereotype.Service;

import org.springframework.transaction.annotation.Transactional;


@Service

public class BorrowingService {


    private static final int BORROW_DAYS = 14;

    private static final int RENEW_DAYS = 7;

    private static final int MAX_ACTIVE = 3;

    private static final List<BorrowingStatus> OPEN = List.of(BorrowingStatus.ACTIVE, BorrowingStatus.OVERDUE);


    private final BorrowingRepository repo;

    private final UserClient userClient;

    private final CatalogClient catalogClient;

    private final FinesClient finesClient;


    public BorrowingService(BorrowingRepository repo, UserClient userClient,

                            CatalogClient catalogClient, FinesClient finesClient) {

        this.repo = repo;

        this.userClient = userClient;

        this.catalogClient = catalogClient;

        this.finesClient = finesClient;

    }


    @Transactional

    @LogExecutionTime

    public BorrowingResponse borrow(BorrowRequest request) {

        Long memberId = resolveMemberId(request.memberId());

        userClient.get(memberId);                                        // 404 if the member does not exist


        BigDecimal unpaid = finesClient.unpaidTotal(memberId).unpaidTotal();

        if (unpaid != null && unpaid.compareTo(BigDecimal.ZERO) > 0) {   // BR-3

            throw ApiException.conflict("Member has unpaid fines (" + unpaid + " EGP)");

        }


        if (repo.countByMemberIdAndStatusIn(memberId, OPEN) >= MAX_ACTIVE) {   // BR-1

            throw ApiException.conflict("Member already has " + MAX_ACTIVE + " active borrowings");

        }


        BookDto book = catalogClient.get(request.bookId());               // 404 if the book does not exist

        if (book.copiesAvailable() == null || book.copiesAvailable() <= 0) {   // BR-2

            throw ApiException.conflict("No copies of this book are available");

        }


        if (repo.existsByMemberIdAndBookIdAndStatusIn(memberId, request.bookId(), OPEN)) {   // BR-5

            throw ApiException.conflict("Member already has this book and has not returned it yet");

        }


        LocalDate today = LocalDate.now();

        Borrowing borrowing = Borrowing.builder()

                .memberId(memberId)

                .bookId(request.bookId())

                .borrowDate(today)

                .dueDate(today.plusDays(BORROW_DAYS))                     // BR-4

                .status(BorrowingStatus.ACTIVE)

                .renewed(false)

                .build();

        Borrowing saved = repo.save(borrowing);


        // The copy is taken in catalog-service. If that call fails we remove our row,

        // because the two services do not share a transaction.

        try {

            catalogClient.decrease(request.bookId());

        } catch (RuntimeException ex) {

            repo.delete(saved);

            throw ex;

        }

        return BorrowingResponse.from(saved);

    }


    @Transactional

    public BorrowingResponse returnBook(Long id) {

        Borrowing borrowing = find(id);

        if (borrowing.getStatus() == BorrowingStatus.RETURNED) {

            throw ApiException.conflict("This borrowing is already returned");

        }


        LocalDate today = LocalDate.now();

        long daysLate = Math.max(0, ChronoUnit.DAYS.between(borrowing.getDueDate(), today));

        borrowing.setReturnDate(today);

        borrowing.setStatus(BorrowingStatus.RETURNED);

        repo.save(borrowing);


        catalogClient.increase(borrowing.getBookId());


        BigDecimal fineAmount = BigDecimal.ZERO;

        if (daysLate > 0) {                                              // BR-6 is calculated in fines-service

            FineDto fine = finesClient.calculate(

                    new CalculateFineRequest(borrowing.getId(), borrowing.getMemberId(), (int) daysLate));

            if (fine != null && fine.amount() != null) {

                fineAmount = fine.amount();

            }

        }

        return BorrowingResponse.from(borrowing, daysLate, fineAmount);

    }


    @Transactional

    public BorrowingResponse renew(Long id) {

        Borrowing borrowing = find(id);

        if (!borrowing.getMemberId().equals(UserContext.userId())) {

            throw ApiException.forbidden("You can only renew your own borrowings");

        }

        if (borrowing.getStatus() == BorrowingStatus.RETURNED) {

            throw ApiException.conflict("This borrowing is already returned");

        }

        if (borrowing.isRenewed()) {                                     // BR-4

            throw ApiException.conflict("A borrowing can be renewed only once");

        }

        if (LocalDate.now().isAfter(borrowing.getDueDate())) {           // BR-4

            throw ApiException.conflict("An overdue borrowing cannot be renewed");

        }

        borrowing.setDueDate(borrowing.getDueDate().plusDays(RENEW_DAYS));

        borrowing.setRenewed(true);

        return BorrowingResponse.from(repo.save(borrowing));

    }


    @Transactional

    public List<BorrowingResponse> myBorrowings() {

        Long memberId = UserContext.userId();

        if (memberId == null) {

            throw ApiException.badRequest("Missing X-User-Id header (call through the gateway)");

        }

        List<Borrowing> borrowings = repo.findByMemberIdOrderByBorrowDateDesc(memberId);

        refreshOverdue(borrowings);

        return borrowings.stream().map(BorrowingResponse::from).toList();

    }


    @Transactional

    public List<BorrowingResponse> list(String status) {

        List<Borrowing> borrowings;

        if (status == null || status.isBlank()) {

            borrowings = repo.findAllByOrderByBorrowDateDesc();

        } else {

            borrowings = repo.findByStatusOrderByDueDateAsc(parseStatus(status));

        }

        refreshOverdue(borrowings);

        return borrowings.stream().map(BorrowingResponse::from).toList();

    }


    @Transactional

    public BorrowingResponse get(Long id) {

        Borrowing borrowing = find(id);

        refreshOverdue(List.of(borrowing));

        return BorrowingResponse.from(borrowing);

    }


    /** Report for fines-service: every copy that is late today. */

    public List<BorrowingResponse> overdue() {

        LocalDate today = LocalDate.now();

        return repo.findByStatusInAndDueDateBeforeOrderByDueDateAsc(OPEN, today)

                .stream()

                .map(b -> BorrowingResponse.from(b, ChronoUnit.DAYS.between(b.getDueDate(), today), BigDecimal.ZERO))

                .toList();

    }


    /** Report for fines-service: the books borrowed most often. */

    public List<PopularBookResponse> popularBooks(int limit) {

        List<PopularBookResponse> result = new ArrayList<>();

        for (Object[] row : repo.countBorrowingsPerBook()) {

            if (result.size() >= limit) {

                break;

            }

            Long bookId = (Long) row[0];

            long count = (Long) row[1];

            result.add(new PopularBookResponse(bookId, titleOf(bookId), count));

        }

        return result;

    }


    private String titleOf(Long bookId) {

        try {

            return catalogClient.get(bookId).title();

        } catch (RuntimeException ex) {

            return "Book " + bookId;   // the catalog may be down, the report should still work

        }

    }


    /**

     * BR-1 and the overdue report both need a correct status, so a borrowing whose due date

     * has passed is moved from ACTIVE to OVERDUE the next time it is read.

     */

    private void refreshOverdue(List<Borrowing> borrowings) {

        LocalDate today = LocalDate.now();

        for (Borrowing b : borrowings) {

            if (b.getStatus() == BorrowingStatus.ACTIVE && today.isAfter(b.getDueDate())) {

                b.setStatus(BorrowingStatus.OVERDUE);

                repo.save(b);

            }

        }

    }


    private Long resolveMemberId(Long fromRequest) {

        String role = UserContext.role();

        if ("MEMBER".equals(role)) {

            Long id = UserContext.userId();

            if (id == null) {

                throw ApiException.badRequest("Missing X-User-Id header (call through the gateway)");

            }

            return id;

        }

        if (fromRequest == null) {

            throw ApiException.badRequest("memberId is required when a librarian borrows for a member");

        }

        return fromRequest;

    }


    private BorrowingStatus parseStatus(String status) {

        try {

            return BorrowingStatus.valueOf(status.trim().toUpperCase());

        } catch (IllegalArgumentException ex) {

            throw ApiException.badRequest("Unknown status " + status + " (use ACTIVE, OVERDUE or RETURNED)");

        }

    }


    private Borrowing find(Long id) {

        return repo.findById(id).orElseThrow(() -> ApiException.notFound("Borrowing " + id + " not found"));

    }

}
