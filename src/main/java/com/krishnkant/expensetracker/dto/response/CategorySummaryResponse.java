package com.krishnkant.expensetracker.dto.response;

import com.krishnkant.expensetracker.enums.Category;

import java.math.BigDecimal;

public record CategorySummaryResponse(
        Category category,
        BigDecimal totalAmount
) {}
