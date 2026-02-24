package com.krishnkant.expensetracker.service;

import com.krishnkant.expensetracker.dto.request.AddExpenseRequest;
import com.krishnkant.expensetracker.dto.request.UpdateExpenseRequest;
import com.krishnkant.expensetracker.dto.response.*;
import com.krishnkant.expensetracker.enums.Category;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

public interface ExpenseService {

    ExpenseResponse addExpense(AddExpenseRequest request, String username);

    ExpenseResponse getExpenseById(Long id, String username);

    PageResponse<ExpenseResponse> getAllExpenses(
            Long userId,
            Category category,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable);

    public List<CategorySummaryResponse> getTotalByCategory(String username);

    RangeSummaryResponse getTotalInRange(
            String username,
            LocalDate start,
            LocalDate end);

    public List<MonthlySummaryResponse> getMonthlySummary(
            String username,
            int year);

    ExpenseResponse updateExpense(
            String publicId,
            UpdateExpenseRequest request,
            Long userId);

    void deleteExpense(String publicId, Long userId);
}