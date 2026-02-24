package com.krishnkant.expensetracker.mapper;

import com.krishnkant.expensetracker.dto.request.AddExpenseRequest;
import com.krishnkant.expensetracker.dto.response.ExpenseResponse;
import com.krishnkant.expensetracker.entity.Expense;
import com.krishnkant.expensetracker.entity.User;

public class ExpenseMapper {

    public static Expense toEntity(AddExpenseRequest request, User user) {

        Expense expense = new Expense();
        expense.setAmount(request.amount());
        expense.setCategory(request.category());
        expense.setPaymentMode(request.paymentMode());
        expense.setExpenseDate(request.expenseDate());
        expense.setNotes(request.notes());
        expense.setUser(user);

        return expense;
    }

    public static ExpenseResponse toResponse(Expense expense) {

        return new ExpenseResponse(
                expense.getPublicId(),
                expense.getAmount(),
                expense.getCategory(),
                expense.getPaymentMode(),
                expense.getExpenseDate(),
                expense.getNotes(),
                expense.getCreatedAt()
        );
    }
}