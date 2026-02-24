package com.krishnkant.expensetracker.service.impl;

import com.krishnkant.expensetracker.dto.request.CreateBudgetRequest;
import com.krishnkant.expensetracker.dto.response.BudgetResponse;
import com.krishnkant.expensetracker.dto.response.BudgetStatusResponse;
import com.krishnkant.expensetracker.entity.Budget;
import com.krishnkant.expensetracker.entity.User;
import com.krishnkant.expensetracker.exception.ResourceNotFoundException;
import com.krishnkant.expensetracker.repository.BudgetRepository;
import com.krishnkant.expensetracker.repository.ExpenseRepository;
import com.krishnkant.expensetracker.repository.UserRepository;
import com.krishnkant.expensetracker.service.BudgetService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;

@Service
@RequiredArgsConstructor
public class BudgetServiceImpl implements BudgetService {

    private final BudgetRepository budgetRepository;
    private final UserRepository userRepository;
    private final ExpenseRepository expenseRepository;

    @Override
    @Transactional
    public BudgetResponse createOrUpdateBudget(
            Long userId,
            CreateBudgetRequest request) {

        User user = userRepository.findById(userId)
                .orElseThrow(() -> new ResourceNotFoundException("User not found"));

        Budget budget = budgetRepository
                .findByUserIdAndMonthAndYear(
                        userId,
                        request.month(),
                        request.year()
                )
                .orElse(
                        Budget.builder()
                                .month(request.month())
                                .year(request.year())
                                .user(user)
                                .build()
                );

        budget.setLimitAmount(request.limitAmount());

        Budget saved = budgetRepository.save(budget);

        return new BudgetResponse(
                saved.getMonth(),
                saved.getYear(),
                saved.getLimitAmount()
        );
    }

    @Override
    public BudgetStatusResponse getBudgetStatus(
            Long userId,
            Integer month,
            Integer year) {

        Budget budget = budgetRepository
                .findByUserIdAndMonthAndYear(userId, month, year)
                .orElseThrow(() -> new ResourceNotFoundException("Budget not found"));

        BigDecimal totalSpent =
                expenseRepository.getMonthlyTotalByUser(
                        userId,
                        month,
                        year
                );

        if (totalSpent == null) {
            totalSpent = BigDecimal.ZERO;
        }

        BigDecimal remaining =
                budget.getLimitAmount().subtract(totalSpent);

        double percentage =
                budget.getLimitAmount().compareTo(BigDecimal.ZERO) == 0
                        ? 0
                        : totalSpent.doubleValue() * 100
                        / budget.getLimitAmount().doubleValue();

        boolean overBudget = remaining.compareTo(BigDecimal.ZERO) < 0;

        String warning = null;

        if (overBudget) {
            warning = "You have exceeded your monthly budget!";
        } else if (percentage >= 80) {
            warning = "Warning: You have used more than 80% of your budget.";
        }

        return new BudgetStatusResponse(
                month,
                year,
                budget.getLimitAmount(),
                totalSpent,
                remaining,
                percentage,
                overBudget,
                warning
        );
    }

    @Override
    public BudgetStatusResponse getCurrentMonthBudget(Long userId) {

        LocalDate now = LocalDate.now();

        return getBudgetStatus(
                userId,
                now.getMonthValue(),
                now.getYear()
        );
    }
}