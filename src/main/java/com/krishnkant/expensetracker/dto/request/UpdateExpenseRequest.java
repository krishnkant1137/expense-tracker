package com.krishnkant.expensetracker.dto.request;

import com.krishnkant.expensetracker.enums.Category;
import com.krishnkant.expensetracker.enums.PaymentMode;

import java.math.BigDecimal;
import java.time.LocalDate;

public record UpdateExpenseRequest(
        BigDecimal amount,
        Category category,
        PaymentMode paymentMode,
        LocalDate expenseDate,
        String notes
) {}