package com.krishnkant.expensetracker.service.impl;

import com.krishnkant.expensetracker.constants.CommonString;
import com.krishnkant.expensetracker.dto.response.*;
import com.krishnkant.expensetracker.entity.*;
import com.krishnkant.expensetracker.enums.Status;
import com.krishnkant.expensetracker.enums.UserRole;
import com.krishnkant.expensetracker.exception.BadRequestException;
import com.krishnkant.expensetracker.exception.ResourceNotFoundException;
import com.krishnkant.expensetracker.mapper.ExpenseMapper;
import com.krishnkant.expensetracker.repository.*;
import com.krishnkant.expensetracker.service.AdminService;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.List;

@Service
@RequiredArgsConstructor
public class AdminServiceImpl implements AdminService {

    private final UserRepository userRepository;
    private final ExpenseRepository expenseRepository;

    @Override
    public PageResponse<UserResponse> getAllUsers(
            Status status,
            String search,
            Pageable pageable) {

        Page<User> page;

        if (status != null && search != null && !search.isBlank()) {
            page = userRepository.findByStatusAndUsernameContainingIgnoreCase(
                    status, search, pageable);

        } else if (status != null) {
            page = userRepository.findByStatus(status, pageable);

        } else if (search != null && !search.isBlank()) {
            page = userRepository.findByUsernameContainingIgnoreCase(search, pageable);

        } else {
            page = userRepository.findAll(pageable);
        }

        Page<UserResponse> responsePage = page.map(user ->
                new UserResponse(
                        user.getPublicId(),
                        user.getUsername(),
                        user.getEmail(),
                        user.getRole()
                )
        );

        return new PageResponse<>(
                responsePage.getContent(),
                responsePage.getNumber(),
                responsePage.getSize(),
                responsePage.getTotalElements(),
                responsePage.getTotalPages()
        );
    }

    @Override
    public UserResponse getUserByPublicId(String publicId) {

        User user = userRepository.findByPublicId(publicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(CommonString.USER_NOT_fOUND));

        return new UserResponse(
                user.getPublicId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole()
        );
    }

    @Override
    public PageResponse<ExpenseResponse> getUserExpenses(
            String userPublicId,
            Pageable pageable) {

        User user = userRepository.findByPublicId(userPublicId)
                .orElseThrow(() ->
                        new ResourceNotFoundException(CommonString.USER_NOT_fOUND));

        Page<ExpenseResponse> page = expenseRepository
                .findAllByUserId(user.getId(), pageable)
                .map(ExpenseMapper::toResponse);

        return new PageResponse<>(
                page.getContent(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages()
        );
    }

    @Override
    public AdminDashboardOverviewResponse getDashboardOverview() {

        long totalUsers = userRepository.count();
        long activeUsers = userRepository.countByStatus(Status.ACTIVE);
        long totalExpensesCount = expenseRepository.count();
        BigDecimal totalAmountSpent = expenseRepository.getTotalAmountSpent();
        long todayExpenseCount = expenseRepository.getTodayExpenseCount();

        return new AdminDashboardOverviewResponse(
                totalUsers,
                activeUsers,
                totalExpensesCount,
                totalAmountSpent,
                todayExpenseCount
        );
    }

    @Override
    public List<AdminMonthlySummaryResponse> getMonthlySummary(int year) {

        List<Object[]> results =
                expenseRepository.getMonthlyAdminSummary(year);

        return results.stream()
                .map(r -> new AdminMonthlySummaryResponse(
                        ((Integer) r[0]),
                        (BigDecimal) r[1]
                ))
                .toList();
    }

    @Override
    @Transactional
    public UserResponse updateUserStatus(
            String publicId,
            Status newStatus,
            User adminUser) {

        User targetUser = userRepository.findByPublicId(publicId)
                .orElseThrow(() -> new ResourceNotFoundException(CommonString.USER_NOT_fOUND));

        if (targetUser.getId().equals(adminUser.getId())) {
            throw new BadRequestException("Admin cannot modify own status");
        }

        if (targetUser.getRole() == UserRole.ADMIN) {
            throw new BadRequestException("Cannot modify another admin");
        }

        if (newStatus == Status.DELETED) {
            throw new BadRequestException("Use delete API to delete user");
        }

        targetUser.setStatus(newStatus);

        return new UserResponse(
                targetUser.getPublicId(),
                targetUser.getUsername(),
                targetUser.getEmail(),
                targetUser.getRole()
        );
    }
}