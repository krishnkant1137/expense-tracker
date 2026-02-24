package com.krishnkant.expensetracker.dto.response;

import java.math.BigDecimal;

public record BudgetStatusResponse(
        Integer month,
        Integer year,
        BigDecimal limitAmount,
        BigDecimal totalSpent,
        BigDecimal remainingAmount,
        Double percentageUsed,
        boolean overBudget,
        String warningMessage

) {}