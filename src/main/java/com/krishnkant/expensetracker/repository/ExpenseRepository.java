package com.krishnkant.expensetracker.repository;

import com.krishnkant.expensetracker.entity.Expense;
import com.krishnkant.expensetracker.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface ExpenseRepository
        extends JpaRepository<Expense, Long>,
        JpaSpecificationExecutor<Expense> {

    Optional<Expense> findByIdAndUserUsernameAndStatus(
            Long id, String username, Status status);

    @Query("""
       SELECT e.category, SUM(e.amount)
       FROM Expense e
       WHERE e.user.username = :username
       GROUP BY e.category
       """)
    List<Object[]> getTotalExpenseByCategory(String username);

    @Query("""
       SELECT SUM(e.amount)
       FROM Expense e
       WHERE e.user.username = :username
       AND e.expenseDate BETWEEN :start AND :end
       """)
    BigDecimal getTotalInDateRange(
            String username,
            LocalDate start,
            LocalDate end);

    @Query("""
       SELECT MONTH(e.expenseDate), SUM(e.amount)
       FROM Expense e
       WHERE e.user.username = :username
           AND YEAR(e.expenseDate) = :year
       GROUP BY MONTH(e.expenseDate)
       """)
    List<Object[]> getMonthlySummary(String username, int year);

    Optional<Expense> findByPublicIdAndUserId(
            String publicId,
            Long userId);

    Page<Expense> findAllByUserId(Long userId, Pageable pageable);


    long count();

    @Query("SELECT COALESCE(SUM(e.amount),0) FROM Expense e")
    BigDecimal getTotalAmountSpent();

    @Query("""
    SELECT COUNT(e)
    FROM Expense e
    WHERE e.expenseDate = CURRENT_DATE
""")
    long getTodayExpenseCount();

    @Query("""
    SELECT MONTH(e.expenseDate), COALESCE(SUM(e.amount),0)
    FROM Expense e
    WHERE YEAR(e.expenseDate) = :year
    GROUP BY MONTH(e.expenseDate)
""")
    List<Object[]> getMonthlyAdminSummary(int year);

    @Query("""
   SELECT SUM(e.amount)
   FROM Expense e
   WHERE e.user.id = :userId
   AND MONTH(e.expenseDate) = :month
   AND YEAR(e.expenseDate) = :year
   AND e.status = 'ACTIVE'
""")
    BigDecimal getMonthlyTotalByUser(
            Long userId,
            Integer month,
            Integer year
    );

    @Query("""
   SELECT e FROM Expense e
   WHERE e.user.id = :userId
   AND e.expenseDate BETWEEN :start AND :end
   AND e.status = 'ACTIVE'
""")
    List<Expense> findAllByUserAndDateRange(
            Long userId,
            LocalDate start,
            LocalDate end
    );
}