package com.krishnkant.expensetracker.dto.request;

import com.krishnkant.expensetracker.enums.Category;
import com.krishnkant.expensetracker.enums.PaymentMode;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateExpenseRequest(

        @Schema(example = "1500", description = "Updated expense amount")
        @DecimalMin(value = "0.01", message = "Amount must be greater than 0")
        BigDecimal amount,

        @Schema(example = "FOOD", description = "Updated category")
        Category category,

        @Schema(example = "UPI", description = "Updated payment mode")
        PaymentMode paymentMode,

        @Schema(example = "2026-02-22", description = "Updated expense date")
        @PastOrPresent(message = "Expense date cannot be in the future")
        LocalDate expenseDate,

        @Schema(example = "Updated dinner note", description = "Updated notes")
        @Size(max = 255, message = "Notes cannot exceed 255 characters")
        String notes
) {}