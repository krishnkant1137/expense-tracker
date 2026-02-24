package com.krishnkant.expensetracker.controller;

import com.krishnkant.expensetracker.constants.ApiPaths;
import com.krishnkant.expensetracker.dto.request.AddExpenseRequest;
import com.krishnkant.expensetracker.dto.request.UpdateExpenseRequest;
import com.krishnkant.expensetracker.dto.response.*;
import com.krishnkant.expensetracker.entity.User;
import com.krishnkant.expensetracker.enums.Category;
import com.krishnkant.expensetracker.service.ExpenseService;
import com.krishnkant.expensetracker.service.ReportService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping(ApiPaths.EXPENSES)
public class ExpenseController {

    private final ExpenseService expenseService;
    private final ReportService reportService;

    public ExpenseController(ExpenseService expenseService, ReportService reportService) {
        this.expenseService = expenseService;
        this.reportService = reportService;
    }

    @PostMapping
    public ResponseEntity<ApiResponse<ExpenseResponse>> addExpense(
            @Valid @RequestBody AddExpenseRequest request,
            HttpServletRequest httpRequest) {

        User user = (User) httpRequest.getAttribute("authenticatedUser");

        ExpenseResponse response =
                expenseService.addExpense(request, user.getUsername());

        return ResponseEntity.status(201).body(
                ApiResponse.success("Expense created successfully", response)
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ExpenseResponse>> getExpense(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {

        User user = (User) httpRequest.getAttribute("authenticatedUser");

        ExpenseResponse response =
                expenseService.getExpenseById(id, user.getUsername());

        return ResponseEntity.ok(
                ApiResponse.success("Expense fetched successfully", response)
        );
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<ExpenseResponse>>> getAllExpenses(
            @RequestParam(required = false) Category category,
            @RequestParam(required = false) BigDecimal minAmount,
            @RequestParam(required = false) BigDecimal maxAmount,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam(required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,
            @ParameterObject Pageable pageable,
            HttpServletRequest httpRequest) {

        User user = (User) httpRequest.getAttribute("authenticatedUser");

        PageResponse<ExpenseResponse> response =
                expenseService.getAllExpenses(
                        user.getId(),
                        category,
                        minAmount,
                        maxAmount,
                        startDate,
                        endDate,
                        pageable
                );

        return ResponseEntity.ok(
                ApiResponse.success("Expenses fetched successfully", response)
        );
    }

    @GetMapping("/summary/category")
    public ResponseEntity<ApiResponse<List<CategorySummaryResponse>>> getTotalByCategory(
            HttpServletRequest request) {

        User user = (User) request.getAttribute("authenticatedUser");

        List<CategorySummaryResponse> response =
                expenseService.getTotalByCategory(user.getUsername());

        return ResponseEntity.ok(
                ApiResponse.success("Category summary fetched successfully", response)
        );
    }

    @GetMapping("/summary/range")
    public ResponseEntity<ApiResponse<RangeSummaryResponse>> getTotalInRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,
            HttpServletRequest request) {

        User user = (User) request.getAttribute("authenticatedUser");

        RangeSummaryResponse response =
                expenseService.getTotalInRange(
                        user.getUsername(),
                        startDate,
                        endDate
                );

        return ResponseEntity.ok(
                ApiResponse.success("Range summary fetched successfully", response)
        );
    }

    @GetMapping("/summary/monthly")
    public ResponseEntity<ApiResponse<List<MonthlySummaryResponse>>> getMonthlySummary(
            @RequestParam int year,
            HttpServletRequest request) {

        User user = (User) request.getAttribute("authenticatedUser");

        List<MonthlySummaryResponse> response =
                expenseService.getMonthlySummary(
                        user.getUsername(),
                        year
                );

        return ResponseEntity.ok(
                ApiResponse.success("Monthly summary fetched successfully", response)
        );
    }

    @PatchMapping("/{publicId}")
    public ResponseEntity<ApiResponse<ExpenseResponse>> updateExpense(
            @PathVariable String publicId,
            @RequestBody UpdateExpenseRequest request,
            HttpServletRequest httpRequest) {

        User user = (User) httpRequest.getAttribute("authenticatedUser");

        ExpenseResponse response =
                expenseService.updateExpense(
                        publicId,
                        request,
                        user.getId()
                );

        return ResponseEntity.ok(
                ApiResponse.success("Expense updated successfully", response)
        );
    }

    @DeleteMapping("/{publicId}")
    public ResponseEntity<ApiResponse<Void>> deleteExpense(
            @PathVariable String publicId,
            HttpServletRequest httpRequest) {

        User user = (User) httpRequest.getAttribute("authenticatedUser");

        expenseService.deleteExpense(
                publicId,
                user.getId()
        );

        return ResponseEntity.ok(
                ApiResponse.success("Expense deleted successfully", null)
        );
    }

    @GetMapping("/report")
    public ResponseEntity<byte[]> downloadReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,
            HttpServletRequest request) {

        User user = (User) request.getAttribute("authenticatedUser");

        byte[] pdf =
                reportService.generateExpenseReport(
                        user.getId(),
                        startDate,
                        endDate
                );

        return ResponseEntity.ok()
                .header("Content-Disposition",
                        "attachment; filename=expense-report.pdf")
                .header("Content-Type", "application/pdf")
                .body(pdf);
    }
}