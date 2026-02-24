package com.krishnkant.expensetracker.controller;

import com.krishnkant.expensetracker.constants.ApiPaths;
import com.krishnkant.expensetracker.dto.request.CreateBudgetRequest;
import com.krishnkant.expensetracker.dto.response.*;
import com.krishnkant.expensetracker.entity.User;
import com.krishnkant.expensetracker.service.BudgetService;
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

    @PostMapping
    public ResponseEntity<ApiResponse<BudgetResponse>> createBudget(
            @Valid @RequestBody CreateBudgetRequest request,
            HttpServletRequest httpRequest) {

        User user = (User) httpRequest.getAttribute("authenticatedUser");

        BudgetResponse response =
                budgetService.createOrUpdateBudget(
                        user.getId(),
                        request
                );

        return ResponseEntity.ok(
                ApiResponse.success("Budget saved successfully", response)
        );
    }

    @GetMapping("/status")
    public ResponseEntity<ApiResponse<BudgetStatusResponse>> getStatus(
            @RequestParam Integer month,
            @RequestParam Integer year,
            HttpServletRequest httpRequest) {

        User user = (User) httpRequest.getAttribute("authenticatedUser");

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

    @GetMapping("/current")
    public ResponseEntity<ApiResponse<BudgetStatusResponse>> getCurrentBudget(
            HttpServletRequest httpRequest) {

        User user = (User) httpRequest.getAttribute("authenticatedUser");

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