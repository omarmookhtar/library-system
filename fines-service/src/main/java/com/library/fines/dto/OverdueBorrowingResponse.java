package com.library.fines.dto;

import java.time.LocalDate;

public record OverdueBorrowingResponse(Long id, Long memberId, Long bookId, LocalDate dueDate,
                                       long daysLate) {
}
