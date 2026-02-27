package com.krishnkant.expensetracker.dto.request;

import jakarta.validation.constraints.*;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;

public record CreateBudgetRequest(

        @Schema(example = "2", description = "Month number (1-12)")
        @NotNull(message = "Month is required")
        @Min(value = 1, message = "Month must be between 1 and 12")
        @Max(value = 12, message = "Month must be between 1 and 12")
        Integer month,

        @Schema(example = "2026", description = "Year (must be current or future)")
        @NotNull(message = "Year is required")
        @Min(value = 2000, message = "Year must be valid")
        Integer year,

        @Schema(example = "50000", description = "Monthly budget limit amount")
        @NotNull(message = "Limit amount is required")
        @DecimalMin(value = "0.01", message = "Limit amount must be greater than 0")
        BigDecimal limitAmount
) {}