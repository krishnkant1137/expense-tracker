package com.krishnkant.expensetracker.dto.request;

import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public record CreateBudgetRequest(

        @Min(1) @Max(12)
        Integer month,

        @Min(2000)
        Integer year,

        @DecimalMin(value = "0.01")
        BigDecimal limitAmount
) {}