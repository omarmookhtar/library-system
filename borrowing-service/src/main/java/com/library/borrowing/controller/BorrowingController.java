package com.library.borrowing.controller;

import com.library.borrowing.dto.BorrowRequest;
import com.library.borrowing.dto.BorrowingResponse;
import com.library.borrowing.service.BorrowingService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/borrowings")
@Tag(name = "Borrowings", description = "Borrow, renew and return books")
public class BorrowingController {

    private final BorrowingService service;

    public BorrowingController(BorrowingService service) {
        this.service = service;
    }

    @Operation(summary = "Borrow a book (MEMBER for himself, LIBRARIAN for a member)",
            description = "Member example: {\"bookId\":1}. Librarian example: {\"memberId\":5,\"bookId\":1}. "
                    + "409 when the member has 3 active borrowings, has unpaid fines, already has this book, or no copy is free.")
    @ApiResponse(responseCode = "201", description = "Borrowing created")
    @ApiResponse(responseCode = "400", description = "Validation failed or memberId missing")
    @ApiResponse(responseCode = "404", description = "Member or book not found")
    @ApiResponse(responseCode = "409", description = "Business rule broken")
    @PostMapping
    public ResponseEntity<BorrowingResponse> borrow(@Valid @RequestBody BorrowRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED).body(service.borrow(request));
    }

    @Operation(summary = "Return a book (LIBRARIAN, ADMIN)",
            description = "The response shows daysLate and the fine that was created in fines-service (5 EGP per late day).")
    @ApiResponse(responseCode = "200", description = "Returned")
    @ApiResponse(responseCode = "404", description = "Borrowing not found")
    @ApiResponse(responseCode = "409", description = "Already returned")
    @PostMapping("/{id}/return")
    public BorrowingResponse returnBook(@PathVariable Long id) {
        return service.returnBook(id);
    }

    @Operation(summary = "Renew my borrowing once (MEMBER)",
            description = "Adds 7 days. 409 when already renewed or when the due date has passed.")
    @ApiResponse(responseCode = "200", description = "Renewed")
    @ApiResponse(responseCode = "403", description = "Not your borrowing")
    @ApiResponse(responseCode = "404", description = "Borrowing not found")
    @ApiResponse(responseCode = "409", description = "Already renewed or overdue")
    @PatchMapping("/{id}/renew")
    public BorrowingResponse renew(@PathVariable Long id) {
        return service.renew(id);
    }

    @Operation(summary = "My borrowings (MEMBER)")
    @ApiResponse(responseCode = "200", description = "OK")
    @GetMapping("/my")
    public List<BorrowingResponse> my() {
        return service.myBorrowings();
    }

    @Operation(summary = "List borrowings (ADMIN, LIBRARIAN)",
            description = "Optional filter: /api/borrowings?status=OVERDUE")
    @ApiResponse(responseCode = "200", description = "OK")
    @ApiResponse(responseCode = "400", description = "Unknown status")
    @GetMapping
    public List<BorrowingResponse> list(@RequestParam(required = false) String status) {
        return service.list(status);
    }

    @Operation(summary = "Get one borrowing (ADMIN, LIBRARIAN)")
    @ApiResponse(responseCode = "200", description = "OK")
    @ApiResponse(responseCode = "404", description = "Borrowing not found")
    @GetMapping("/{id}")
    public BorrowingResponse get(@PathVariable Long id) {
        return service.get(id);
    }
}
