package com.krishnkant.expensetracker.dto.response;

import com.krishnkant.expensetracker.enums.UserRole;

public record UserResponse(
        String publicId,
        String username,
        String email,
        UserRole role
) {}