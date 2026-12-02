package com.library.borrowing.client.dto;

public record CalculateFineRequest(Long borrowingId, Long memberId, int daysLate) {
}
