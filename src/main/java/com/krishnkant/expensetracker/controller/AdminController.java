package com.krishnkant.expensetracker.controller;

import com.krishnkant.expensetracker.constants.ApiPaths;
import com.krishnkant.expensetracker.constants.CommonString;
import com.krishnkant.expensetracker.dto.response.*;
import com.krishnkant.expensetracker.entity.User;
import com.krishnkant.expensetracker.enums.Status;
import com.krishnkant.expensetracker.service.AdminService;
import com.krishnkant.expensetracker.util.AdminValidator;
import io.swagger.v3.oas.annotations.Operation;
import jakarta.servlet.http.HttpServletRequest;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;

@RestController
@RequestMapping(ApiPaths.ADMIN)
@RequiredArgsConstructor
public class AdminController {

    private final AdminService adminService;

    @Operation(
            summary = "Get all users",
            description = "Fetches list of all registered users (Admin only)"
    )
    @GetMapping("/users")
    public ResponseEntity<ApiResponse<PageResponse<UserResponse>>> getAllUsers(
            @RequestParam(required = false, defaultValue = "ACTIVE") Status status,
            @RequestParam(required = false) String Username,
            @PageableDefault(
                    page = 0,
                    size = 5,
                    sort = "createdAt",
                    direction = Sort.Direction.DESC
            ) Pageable pageable,
            HttpServletRequest request) {

        User user = (User) request.getAttribute(CommonString.AUTHENTICATED_USER);
        AdminValidator.validateAdmin(user);

        PageResponse<UserResponse> response =
                adminService.getAllUsers(status, Username, pageable);

        return ResponseEntity.ok(
                ApiResponse.success("Users fetched successfully", response)
        );
    }

    @Operation(
            summary = "Get user by public ID",
            description = "Fetches detailed information of a specific user using publicId"
    )
    @GetMapping("/users/{publicId}")
    public ResponseEntity<ApiResponse<UserResponse>> getUserByPublicId(
            @PathVariable String publicId,
            HttpServletRequest request) {

        User user = (User) request.getAttribute(CommonString.AUTHENTICATED_USER);
        AdminValidator.validateAdmin(user);

        UserResponse response =
                adminService.getUserByPublicId(publicId);

        return ResponseEntity.ok(
                ApiResponse.success("User fetched successfully", response)
        );
    }

    @Operation(
            summary = "Get user expenses",
            description = "Fetches all expenses of a specific user using publicId (Admin view)"
    )
    @GetMapping("/users/{publicId}/expenses")
    public ResponseEntity<ApiResponse<PageResponse<ExpenseResponse>>> getUserExpenses(
            @PathVariable String publicId,
            Pageable pageable,
            HttpServletRequest request) {

        User user = (User) request.getAttribute(CommonString.AUTHENTICATED_USER);
        AdminValidator.validateAdmin(user);

        PageResponse<ExpenseResponse> response =
                adminService.getUserExpenses(publicId, pageable);

        return ResponseEntity.ok(
                ApiResponse.success("User expenses fetched successfully", response)
        );
    }

    @Operation(
            summary = "Get dashboard overview",
            description = "Returns overall system statistics including total users and expenses"
    )
    @GetMapping("/dashboard/overview")
    public ResponseEntity<ApiResponse<AdminDashboardOverviewResponse>> getOverview(
            HttpServletRequest request) {

        User user = (User) request.getAttribute(CommonString.AUTHENTICATED_USER);
        AdminValidator.validateAdmin(user);

        AdminDashboardOverviewResponse response =
                adminService.getDashboardOverview();

        return ResponseEntity.ok(
                ApiResponse.success("Dashboard overview fetched successfully", response)
        );
    }

    @Operation(
            summary = "Get monthly dashboard data",
            description = "Returns month-wise expense statistics for admin analytics"
    )
    @GetMapping("/dashboard/monthly")
    public ResponseEntity<ApiResponse<List<AdminMonthlySummaryResponse>>> getMonthlySummary(
            @RequestParam int year,
            HttpServletRequest request) {

        User user = (User) request.getAttribute(CommonString.AUTHENTICATED_USER);
        AdminValidator.validateAdmin(user);

        List<AdminMonthlySummaryResponse> response =
                adminService.getMonthlySummary(year);

        return ResponseEntity.ok(
                ApiResponse.success("Monthly summary fetched successfully", response)
        );
    }

    @Operation(
            summary = "Update user status",
            description = "Activates or deactivates a user account using publicId"
    )
    @PatchMapping("/users/{publicId}/status")
    public ResponseEntity<ApiResponse<UserResponse>> updateUserStatus(
            @PathVariable String publicId,
            @RequestParam Status status,
            HttpServletRequest request) {

        User admin = (User) request.getAttribute(CommonString.AUTHENTICATED_USER);
        AdminValidator.validateAdmin(admin);

        UserResponse response =
                adminService.updateUserStatus(publicId, status, admin);

        return ResponseEntity.ok(
                ApiResponse.success("User status updated successfully", response)
        );
    }
}