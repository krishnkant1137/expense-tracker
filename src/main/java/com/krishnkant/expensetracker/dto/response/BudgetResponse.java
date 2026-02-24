package com.krishnkant.expensetracker.dto.response;

import java.math.BigDecimal;

public record BudgetResponse(
        Integer month,
        Integer year,
        BigDecimal limitAmount
) {}