package com.library.catalog.dto;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public record BookRequest(
        @NotBlank @Size(max = 20) String isbn,
        @NotBlank @Size(max = 200) String title,
        @NotBlank @Size(max = 120) String author,
        @Size(max = 60) String category,
        @NotNull @Min(value = 1, message = "must be at least 1") Integer totalCopies,
        @NotNull @DecimalMin(value = "0.0", message = "must be 0 or more") BigDecimal price) {
}
