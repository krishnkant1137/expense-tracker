package com.krishnkant.expensetracker.specification;

import com.krishnkant.expensetracker.entity.Expense;
import com.krishnkant.expensetracker.enums.Category;
import com.krishnkant.expensetracker.enums.Status;
import org.springframework.data.jpa.domain.Specification;

import java.math.BigDecimal;
import java.time.LocalDate;

public class ExpenseSpecification {

    public static Specification<Expense> belongsToUser(Long userId) {
        return (root, query, cb) ->
                cb.equal(root.get("user").get("id"), userId);
    }

    public static Specification<Expense> hasCategory(Category category) {
        return (root, query, cb) ->
                category == null ? null :
                        cb.equal(root.get("category"), category); //root.get() -> //mtlb Expense table ka category column.
    }                                                             //SELECT * FROM expenses WHERE category='FOOD'

    public static Specification<Expense> amountGreaterThan(BigDecimal min) {
        return (root, query, cb) ->
                min == null ? null :
                        cb.greaterThanOrEqualTo(root.get("amount"), min);
    }

    public static Specification<Expense> amountLessThan(BigDecimal max) {
        return (root, query, cb) ->
                max == null ? null :
                        cb.lessThanOrEqualTo(root.get("amount"), max);
    }

    public static Specification<Expense> dateAfter(LocalDate startDate) {
        return (root, query, cb) ->
                startDate == null ? null :
                        cb.greaterThanOrEqualTo(root.get("expenseDate"), startDate);
    }

    public static Specification<Expense> dateBefore(LocalDate endDate) {
        return (root, query, cb) ->
                endDate == null ? null :
                        cb.lessThanOrEqualTo(root.get("expenseDate"), endDate);
    }
}