package com.krishnkant.expensetracker.service;

import com.krishnkant.expensetracker.dto.request.CreateBudgetRequest;
import com.krishnkant.expensetracker.dto.response.BudgetResponse;
import com.krishnkant.expensetracker.dto.response.BudgetStatusResponse;

public interface BudgetService {

    BudgetResponse createOrUpdateBudget(
            Long userId,
            CreateBudgetRequest request
    );

    BudgetStatusResponse getBudgetStatus(
            Long userId,
            Integer month,
            Integer year
    );

    BudgetStatusResponse getCurrentMonthBudget(Long userId);
}