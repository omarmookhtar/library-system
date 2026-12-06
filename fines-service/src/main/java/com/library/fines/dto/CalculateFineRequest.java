package com.library.fines.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record CalculateFineRequest(@NotNull Long borrowingId,
                                   @NotNull Long memberId,
                                   @Min(value = 1, message = "must be at least 1 late day") int daysLate) {
}
