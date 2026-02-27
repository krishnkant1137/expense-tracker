package com.krishnkant.expensetracker.controller;

import com.krishnkant.expensetracker.constants.ApiPaths;
import com.krishnkant.expensetracker.constants.CommonString;
import com.krishnkant.expensetracker.dto.request.CreateBudgetRequest;
import com.krishnkant.expensetracker.dto.response.*;
import com.krishnkant.expensetracker.entity.User;
import com.krishnkant.expensetracker.service.BudgetService;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping(ApiPaths.BUDGETS)
@RequiredArgsConstructor
public class BudgetController {

    private final BudgetService budgetService;

    @Operation(
            summary = "create budget of this month or future month",
            description = "cannot create budget for past month or year. only this or future"
    )
    @PostMapping
    public ResponseEntity<ApiResponse<BudgetResponse>> createBudget(
            @Valid @RequestBody CreateBudgetRequest request,
            HttpServletRequest httpRequest) {

        User user = (User) httpRequest.getAttribute(CommonString.AUTHENTICATED_USER);

        BudgetResponse response =
                budgetService.createOrUpdateBudget(
                        user.getId(),
                        request
                );

        return ResponseEntity.ok(
                ApiResponse.success("Budget saved successfully", response)
        );
    }


    @Operation(
            summary = "get budget status of custom month",
            description = ""
    )
    @GetMapping("/status")
    public ResponseEntity<ApiResponse<BudgetStatusResponse>> getStatus(
            @RequestParam Integer month,
            @RequestParam Integer year,
            HttpServletRequest httpRequest) {

        User user = (User) httpRequest.getAttribute(CommonString.AUTHENTICATED_USER);

        BudgetStatusResponse response =
                budgetService.getBudgetStatus(
                        user.getId(),
                        month,
                        year
                );

        return ResponseEntity.ok(
                ApiResponse.success("Budget status fetched successfully", response)
        );
    }

    @Operation(
            summary = "get current month budget",
            description = ""
    )
    @GetMapping("/current")
    public ResponseEntity<ApiResponse<BudgetStatusResponse>> getCurrentBudget(
            HttpServletRequest httpRequest) {

        User user = (User) httpRequest.getAttribute(CommonString.AUTHENTICATED_USER);

        BudgetStatusResponse response =
                budgetService.getCurrentMonthBudget(
                        user.getId()
                );

        return ResponseEntity.ok(
                ApiResponse.success(
                        "Current month budget fetched successfully",
                        response
                )
        );
    }
}