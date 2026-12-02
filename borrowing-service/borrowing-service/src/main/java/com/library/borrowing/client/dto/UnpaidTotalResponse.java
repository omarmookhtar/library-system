package com.library.borrowing.client.dto;

import java.math.BigDecimal;

public record UnpaidTotalResponse(Long memberId, BigDecimal unpaidTotal) {
}
