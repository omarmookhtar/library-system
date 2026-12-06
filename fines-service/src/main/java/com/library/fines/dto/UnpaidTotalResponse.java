package com.library.fines.dto;

import java.math.BigDecimal;

public record UnpaidTotalResponse(Long memberId, BigDecimal unpaidTotal) {
}
