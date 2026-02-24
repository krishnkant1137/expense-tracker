package com.krishnkant.expensetracker.service;

import com.krishnkant.expensetracker.dto.request.LoginRequest;
import com.krishnkant.expensetracker.dto.request.RegisterRequest;
import com.krishnkant.expensetracker.dto.response.AuthResponse;
import com.krishnkant.expensetracker.dto.response.UserResponse;

public interface AuthService {

    UserResponse register(RegisterRequest request);

    AuthResponse login(LoginRequest request);

    UserResponse getCurrentUser(String username);
}