package com.krishnkant.expensetracker.service.impl;

import com.krishnkant.expensetracker.constants.CommonString;
import com.krishnkant.expensetracker.dto.request.AddExpenseRequest;
import com.krishnkant.expensetracker.dto.request.UpdateExpenseRequest;
import com.krishnkant.expensetracker.dto.response.*;
import com.krishnkant.expensetracker.entity.Expense;
import com.krishnkant.expensetracker.entity.User;
import com.krishnkant.expensetracker.enums.Category;
import com.krishnkant.expensetracker.enums.Status;
import com.krishnkant.expensetracker.exception.BadRequestException;
import com.krishnkant.expensetracker.exception.ResourceNotFoundException;
import com.krishnkant.expensetracker.mapper.ExpenseMapper;
import com.krishnkant.expensetracker.repository.ExpenseRepository;
import com.krishnkant.expensetracker.repository.UserRepository;
import com.krishnkant.expensetracker.service.ExpenseService;
import com.krishnkant.expensetracker.specification.ExpenseSpecification;
import jakarta.transaction.Transactional;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ExpenseServiceImpl implements ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final UserRepository userRepository;




    public ExpenseServiceImpl(ExpenseRepository expenseRepository,
                              UserRepository userRepository) {
        this.expenseRepository = expenseRepository;
        this.userRepository = userRepository;
    }

    @Override
    @Transactional
    public ExpenseResponse addExpense(AddExpenseRequest request, String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(CommonString.USER_NOT_fOUND));

        if (request.expenseDate().isAfter(LocalDate.now())) {
            throw new BadRequestException(CommonString.EXPENSE_DATE_CANNOT_BE_IN_FUTURE);
        }

        if (request.expenseDate().isAfter(LocalDate.now())) {
            throw new BadRequestException(CommonString.EXPENSE_DATE_CANNOT_BE_IN_FUTURE);
        }

        Expense expense = ExpenseMapper.toEntity(request, user);

        Expense savedExpense = expenseRepository.save(expense);



        return ExpenseMapper.toResponse(savedExpense);
    }

    @Override
    public ExpenseResponse getExpenseById(Long id, String username) {

        Expense expense = expenseRepository
                .findByIdAndUserUsernameAndStatus(id, username, Status.ACTIVE)
                .orElseThrow(() -> new ResourceNotFoundException(CommonString.EXPENSE_NOT_fOUND));

        return ExpenseMapper.toResponse(expense);
    }

    @Override
    public PageResponse<ExpenseResponse> getAllExpenses(
            Long userId,
            Category category,
            BigDecimal minAmount,
            BigDecimal maxAmount,
            LocalDate startDate,
            LocalDate endDate,
            Pageable pageable) {

        Specification<Expense> spec = Specification
                .where(ExpenseSpecification.belongsToUser(userId))
                .and(ExpenseSpecification.hasCategory(category))
                .and(ExpenseSpecification.amountGreaterThan(minAmount))
                .and(ExpenseSpecification.amountLessThan(maxAmount))
                .and(ExpenseSpecification.dateAfter(startDate))
                .and(ExpenseSpecification.dateBefore(endDate));

        Page<ExpenseResponse> page = expenseRepository
                .findAll(spec, pageable)
                .map(ExpenseMapper::toResponse); //.map(expense -> ExpenseMapper.toResponse(expense))

        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Override
    public List<CategorySummaryResponse> getTotalByCategory(String username) {

        List<Object[]> results = expenseRepository.getTotalExpenseByCategory(username);

        return results.stream()
                .map(r -> new CategorySummaryResponse(
                        (Category) r[0],
                        (BigDecimal) r[1]
                ))
                .toList();
    }

    @Override
    public RangeSummaryResponse getTotalInRange(
            String username,
            LocalDate start,
            LocalDate end) {

        BigDecimal total =
                expenseRepository.getTotalInDateRange(username, start, end);

        if (total == null) {
            total = BigDecimal.ZERO;
        }

        return new RangeSummaryResponse(
                start,
                end,
                total
        );
    }
    @Override
    public List<MonthlySummaryResponse> getMonthlySummary(
            String username,
            int year) {

        List<Object[]> results =
                expenseRepository.getMonthlySummary(username, year);

        return results.stream()
                .map(r -> new MonthlySummaryResponse(
                        ((Integer) r[0]),
                        (BigDecimal) r[1]
                ))
                .toList();
    }

    @Override
    @Transactional
    public ExpenseResponse updateExpense(
            String publicId,
            UpdateExpenseRequest request,
            Long userId) {

        Expense expense = expenseRepository
                .findByPublicIdAndUserId(publicId, userId)
                .orElseThrow(() -> new ResourceNotFoundException(CommonString.EXPENSE_NOT_fOUND));

        if (request.amount() != null &&
                request.amount().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException(CommonString.AMOUNT_MUST_BE_GREATER_THAN_ZERO);
        }

        if (request.expenseDate() != null &&
                request.expenseDate().isAfter(LocalDate.now())) {
            throw new BadRequestException(CommonString.EXPENSE_DATE_CANNOT_BE_IN_FUTURE);
        }

        if (request.amount() != null) {
            expense.setAmount(request.amount());
        }

        if (request.category() != null) {
            expense.setCategory(request.category());
        }

        if (request.paymentMode() != null) {
            expense.setPaymentMode(request.paymentMode());
        }

        if (request.expenseDate() != null) {
            expense.setExpenseDate(request.expenseDate());
        }

        if (request.notes() != null) {
            expense.setNotes(request.notes());
        }

        Expense updated = expenseRepository.save(expense);

        return ExpenseMapper.toResponse(updated);
    }

    @Override
    @Transactional
    public void deleteExpense(String publicId, Long userId) {

        Expense expense = expenseRepository
                .findByPublicIdAndUserId(publicId, userId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(CommonString.EXPENSE_NOT_fOUND));

        expenseRepository.delete(expense);
    }
}