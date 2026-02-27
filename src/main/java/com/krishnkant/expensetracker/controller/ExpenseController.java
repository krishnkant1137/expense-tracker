package com.krishnkant.expensetracker.controller;

import com.krishnkant.expensetracker.constants.ApiPaths;
import com.krishnkant.expensetracker.constants.CommonString;
import com.krishnkant.expensetracker.dto.request.AddExpenseRequest;
import com.krishnkant.expensetracker.dto.request.UpdateExpenseRequest;
import com.krishnkant.expensetracker.dto.response.*;
import com.krishnkant.expensetracker.entity.User;
import com.krishnkant.expensetracker.enums.Category;
import com.krishnkant.expensetracker.service.ExpenseService;
import com.krishnkant.expensetracker.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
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

    @Operation(
            summary = "Create new expense",
            description = "Creates a new expense entry for the authenticated user with amount, category, payment mode and date"
    )
    @PostMapping
    public ResponseEntity<ApiResponse<ExpenseResponse>> addExpense(
            @Valid @RequestBody AddExpenseRequest request,
            HttpServletRequest httpRequest) {

        User user = (User) httpRequest.getAttribute(CommonString.AUTHENTICATED_USER);

        ExpenseResponse response =
                expenseService.addExpense(request, user.getUsername());

        return ResponseEntity.status(201).body(
                ApiResponse.success("Expense created successfully", response)
        );
    }

    @Operation(
            summary = "Get expense by public ID",
            description = "Returns details of a specific expense using its publicId"
    )
    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ExpenseResponse>> getExpense(
            @PathVariable Long id,
            HttpServletRequest httpRequest) {

        User user = (User) httpRequest.getAttribute(CommonString.AUTHENTICATED_USER);

        ExpenseResponse response =
                expenseService.getExpenseById(id, user.getUsername());

        return ResponseEntity.ok(
                ApiResponse.success("Expense fetched successfully", response)
        );
    }

    @Operation(
            summary = "Get user expenses",
            description = "Fetches paginated list of expenses for the authenticated user"
    )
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

        User user = (User) httpRequest.getAttribute(CommonString.AUTHENTICATED_USER);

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

    @Operation(
            summary = "get category wise expense totalAmount",
            description = ""
    )
    @GetMapping("/summary/category")
    public ResponseEntity<ApiResponse<List<CategorySummaryResponse>>> getTotalByCategory(
            HttpServletRequest request) {

        User user = (User) request.getAttribute(CommonString.AUTHENTICATED_USER);

        List<CategorySummaryResponse> response =
                expenseService.getTotalByCategory(user.getUsername());

        return ResponseEntity.ok(
                ApiResponse.success("Category summary fetched successfully", response)
        );
    }

    @Operation(
            summary = "get all expense total amount b/w 2 date",
            description = ""
    )
    @GetMapping("/summary/range")
    public ResponseEntity<ApiResponse<RangeSummaryResponse>> getTotalInRange(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,
            HttpServletRequest request) {

        User user = (User) request.getAttribute(CommonString.AUTHENTICATED_USER);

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

    @Operation(
            summary = "get each months total expense amount",
            description = "only for current year"
    )
    @GetMapping("/summary/monthly")
    public ResponseEntity<ApiResponse<List<MonthlySummaryResponse>>> getMonthlySummary(
            @RequestParam int year,
            HttpServletRequest request) {

        User user = (User) request.getAttribute(CommonString.AUTHENTICATED_USER);

        List<MonthlySummaryResponse> response =
                expenseService.getMonthlySummary(
                        user.getUsername(),
                        year
                );

        return ResponseEntity.ok(
                ApiResponse.success("Monthly summary fetched successfully", response)
        );
    }

    @Operation(
            summary = "Update expense",
            description = "Updates selected fields of an existing expense using publicId"
    )
    @PatchMapping("/{publicId}")
    public ResponseEntity<ApiResponse<ExpenseResponse>> updateExpense(
            @PathVariable String publicId,
            @RequestBody UpdateExpenseRequest request,
            HttpServletRequest httpRequest) {

        User user = (User) httpRequest.getAttribute(CommonString.AUTHENTICATED_USER);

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

    @Operation(
            summary = "Delete expense",
            description = "Deletes an expense record using its publicId"
    )
    @DeleteMapping("/{publicId}")
    public ResponseEntity<ApiResponse<Void>> deleteExpense(
            @PathVariable String publicId,
            HttpServletRequest httpRequest) {

        User user = (User) httpRequest.getAttribute(CommonString.AUTHENTICATED_USER);

        expenseService.deleteExpense(
                publicId,
                user.getId()
        );

        return ResponseEntity.ok(
                ApiResponse.success("Expense deleted successfully", null)
        );
    }

    @Operation(
            summary = "Download expense report",
            description = "Generates and downloads a PDF report of expenses within the specified date range"
    )
    @GetMapping("/report")
    public ResponseEntity<byte[]> downloadReport(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate startDate,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            LocalDate endDate,
            HttpServletRequest request) {

        User user = (User) request.getAttribute(CommonString.AUTHENTICATED_USER);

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