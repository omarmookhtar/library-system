package com.library.fines.dto;

import java.math.BigDecimal;

public record FineSummaryResponse(long totalFines, long unpaidCount, long paidCount,
                                  BigDecimal unpaidAmount, BigDecimal paidAmount,
                                  long overdueBorrowings) {
}
