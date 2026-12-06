package com.library.fines.dto;

import com.library.fines.entity.Fine;
import java.math.BigDecimal;
import java.time.LocalDateTime;

public record FineResponse(Long id, Long borrowingId, Long memberId, Integer daysLate,
                           BigDecimal amount, String status, LocalDateTime createdAt,
                           LocalDateTime paidAt) {

    public static FineResponse from(Fine fine) {
        return new FineResponse(fine.getId(), fine.getBorrowingId(), fine.getMemberId(),
                fine.getDaysLate(), fine.getAmount(), fine.getStatus().name(),
                fine.getCreatedAt(), fine.getPaidAt());
    }
}
