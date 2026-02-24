package com.krishnkant.expensetracker.dto.response;

import java.math.BigDecimal;

public record MonthlySummaryResponse(
        int month,
        BigDecimal totalAmount
) {}