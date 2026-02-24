package com.krishnkant.expensetracker.dto.response;

import java.math.BigDecimal;

public record AdminDashboardOverviewResponse(
        long totalUsers,
        long activeUsers,
        long totalExpensesCount,
        BigDecimal totalAmountSpent,
        long todayExpenseCount
) {}