package com.krishnkant.expensetracker.service;

import com.krishnkant.expensetracker.dto.response.*;
import com.krishnkant.expensetracker.entity.User;
import com.krishnkant.expensetracker.enums.Status;
import org.springframework.data.domain.Pageable;

import java.util.List;

public interface AdminService {

    PageResponse<UserResponse> getAllUsers(
            Status status,
            String search,
            Pageable pageable
    );
    UserResponse getUserByPublicId(String publicId);

    PageResponse<ExpenseResponse> getUserExpenses(
            String userPublicId,
            Pageable pageable);

    AdminDashboardOverviewResponse getDashboardOverview();

    List<AdminMonthlySummaryResponse> getMonthlySummary(int year);

    UserResponse updateUserStatus(
            String publicId,
            Status newStatus,
            User adminUser);
}