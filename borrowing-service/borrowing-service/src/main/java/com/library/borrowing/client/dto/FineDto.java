package com.library.borrowing.client.dto;

import java.math.BigDecimal;

public record FineDto(Long id, Long borrowingId, Long memberId, Integer daysLate,
                      BigDecimal amount, String status) {
}
