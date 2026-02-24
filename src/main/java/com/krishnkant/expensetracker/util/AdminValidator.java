package com.krishnkant.expensetracker.util;

import com.krishnkant.expensetracker.entity.User;
import com.krishnkant.expensetracker.enums.UserRole;
import com.krishnkant.expensetracker.exception.UnauthorizedException;

public class AdminValidator {

    public static void validateAdmin(User user) {
        if (user.getRole() != UserRole.ADMIN) {
            throw new UnauthorizedException("Access denied. Admin only.");
        }
    }
}