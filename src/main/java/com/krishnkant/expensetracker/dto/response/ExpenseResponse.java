package com.krishnkant.expensetracker.dto.response;

import com.krishnkant.expensetracker.enums.Category;
import com.krishnkant.expensetracker.enums.PaymentMode;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public record ExpenseResponse(
        String publicId,
        BigDecimal amount,
        Category category,
        PaymentMode paymentMode,
        LocalDate expenseDate,
        String notes,
        LocalDateTime createdAt
) {}