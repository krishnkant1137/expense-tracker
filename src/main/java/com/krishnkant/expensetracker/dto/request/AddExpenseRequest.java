package com.krishnkant.expensetracker.dto.request;

import com.krishnkant.expensetracker.enums.Category;
import com.krishnkant.expensetracker.enums.PaymentMode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AddExpenseRequest(

        @Schema(example = "1200", description = "Expense amount")
        @NotNull(message = "Amount is required")
        @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
        BigDecimal amount,

        @Schema(example = "FOOD", description = "Expense category")
        @NotNull(message = "Category is required")
        Category category,

        @Schema(example = "UPI", description = "Payment mode")
        @NotNull(message = "Payment mode is required")
        PaymentMode paymentMode,

        @Schema(example = "2026-02-22", description = "Date of expense")
        @NotNull(message = "Expense date is required")
        @PastOrPresent(message = "Expense date cannot be in the future")
        LocalDate expenseDate,

        @Schema(example = "Dinner with team", description = "Optional notes")
        @Size(max = 255, message = "Notes cannot exceed 255 characters")
        String notes
) {}