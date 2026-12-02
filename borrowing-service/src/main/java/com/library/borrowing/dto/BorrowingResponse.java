package com.library.borrowing.dto;

import com.library.borrowing.entity.Borrowing;
import java.math.BigDecimal;
import java.time.LocalDate;

public record BorrowingResponse(Long id, Long memberId, Long bookId, LocalDate borrowDate,
                                LocalDate dueDate, LocalDate returnDate, String status,
                                boolean renewed, long daysLate, BigDecimal fineAmount) {

    public static BorrowingResponse from(Borrowing b) {
        return from(b, 0, BigDecimal.ZERO);
    }

    public static BorrowingResponse from(Borrowing b, long daysLate, BigDecimal fineAmount) {
        return new BorrowingResponse(b.getId(), b.getMemberId(), b.getBookId(), b.getBorrowDate(),
                b.getDueDate(), b.getReturnDate(), b.getStatus().name(), b.isRenewed(),
                daysLate, fineAmount);
    }
}
