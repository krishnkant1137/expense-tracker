package com.krishnkant.expensetracker.controller;

import com.krishnkant.expensetracker.constants.ApiPaths;
import com.krishnkant.expensetracker.dto.response.*;
import com.krishnkant.expensetracker.entity.User;
import com.krishnkant.expensetracker.enums.Status;
import com.krishnkant.expensetracker.service.AdminService;
import com.krishnkant.expensetracker.util.AdminValidator;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping(ApiPaths.ADMIN)
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @GetMapping("/users")
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getAllUsers(
            Pageable pageable,
            HttpServletRequest request) {

        User user = (User) request.getAttribute("authenticatedUser");
        AdminValidator.validateAdmin(user);

        PageResponse<UserResponse> response =
                adminService.getAllUsers(pageable);

        return ResponseEntity.ok(
                ApiResponse.success("Users fetched successfully", response)
        );
    }

    @GetMapping("/users/{publicId}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserByPublicId(
            @PathVariable String publicId,
            HttpServletRequest request) {

        User user = (User) request.getAttribute("authenticatedUser");
        AdminValidator.validateAdmin(user);

        UserResponse response =
                adminService.getUserByPublicId(publicId);

        return ResponseEntity.ok(
                ApiResponse.success("User fetched successfully", response)
        );
    }

    @GetMapping("/users/{publicId}/expenses")
    public ResponseEntity<ApiResponse<PageResponse<ExpenseResponse>>> getUserExpenses(
            @PathVariable String publicId,
            Pageable pageable,
            HttpServletRequest request) {

        User user = (User) request.getAttribute("authenticatedUser");
        AdminValidator.validateAdmin(user);

        PageResponse<ExpenseResponse> response =
                adminService.getUserExpenses(publicId, pageable);

        return ResponseEntity.ok(
                ApiResponse.success("User expenses fetched successfully", response)
        );
    }

    @GetMapping("/dashboard/overview")
    public ResponseEntity<ApiResponse<AdminDashboardOverviewResponse>> getOverview(
            HttpServletRequest request) {

        User user = (User) request.getAttribute("authenticatedUser");
        AdminValidator.validateAdmin(user);

        AdminDashboardOverviewResponse response =
                adminService.getDashboardOverview();

        return ResponseEntity.ok(
                ApiResponse.success("Dashboard overview fetched successfully", response)
        );
    }

    @GetMapping("/dashboard/monthly")
    public ResponseEntity<ApiResponse<List<AdminMonthlySummaryResponse>>> getMonthlySummary(
            @RequestParam int year,
            HttpServletRequest request) {

        User user = (User) request.getAttribute("authenticatedUser");
        AdminValidator.validateAdmin(user);

        List<AdminMonthlySummaryResponse> response =
                adminService.getMonthlySummary(year);

        return ResponseEntity.ok(
                ApiResponse.success("Monthly summary fetched successfully", response)
        );
    }

    @PatchMapping("/users/{publicId}/status")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserStatus(
            @PathVariable String publicId,
            @RequestParam Status status,
            HttpServletRequest request) {

        User admin = (User) request.getAttribute("authenticatedUser");
        AdminValidator.validateAdmin(admin);

        UserResponse response =
                adminService.updateUserStatus(publicId, status, admin);

        return ResponseEntity.ok(
                ApiResponse.success("User status updated successfully", response)
        );
    }
}