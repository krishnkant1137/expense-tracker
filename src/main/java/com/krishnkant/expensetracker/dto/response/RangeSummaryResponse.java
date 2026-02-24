package com.krishnkant.expensetracker.dto.response;

import java.math.BigDecimal;
import java.time.LocalDate;

public record RangeSummaryResponse(
        LocalDate startDate,
        LocalDate endDate,
        BigDecimal totalAmount
) {}