package com.krishnkant.expensetracker.dto.request;

import com.krishnkant.expensetracker.enums.Category;
import com.krishnkant.expensetracker.enums.PaymentMode;
import io.swagger.v3.oas.annotations.media.Schema;

import java.math.BigDecimal;
import java.time.LocalDate;

public record AddExpenseRequest(

        @Schema(example = "1200.50", description = "Expense amount")
        BigDecimal amount,

        @Schema(example = "FOOD", description = "Expense category")
        Category category,

        @Schema(example = "UPI", description = "Payment mode")
        PaymentMode paymentMode,

        @Schema(example = "2026-02-22", description = "Date of expense")
        LocalDate expenseDate,

        @Schema(example = "Dinner with team", description = "Optional notes")
        String notes
) {}
