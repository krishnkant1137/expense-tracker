package com.krishnkant.expensetracker.dto.response;

import java.math.BigDecimal;

public record AdminMonthlySummaryResponse(
        int month,
        BigDecimal total
) {}