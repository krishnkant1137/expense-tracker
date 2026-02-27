package com.krishnkant.expensetracker.service.impl;

import com.krishnkant.expensetracker.constants.CommonString;
import com.krishnkant.expensetracker.dto.request.*;
import com.krishnkant.expensetracker.dto.response.*;
import com.krishnkant.expensetracker.entity.User;
import com.krishnkant.expensetracker.enums.Status;
import com.krishnkant.expensetracker.enums.UserRole;
import com.krishnkant.expensetracker.exception.*;
import com.krishnkant.expensetracker.repository.UserRepository;
import com.krishnkant.expensetracker.service.AuthService;
import lombok.RequiredArgsConstructor;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserRepository userRepository;
    private final BCryptPasswordEncoder passwordEncoder;




    @Override
    public UserResponse register(RegisterRequest request) {

        if (userRepository.findByUsername(request.username()).isPresent()) {
            throw new BadRequestException("Username already exists");
        }

        if (userRepository.findByEmail(request.email()).isPresent()) {
            throw new BadRequestException("Email already exists");
        }


        User user = User.builder()
                .username(request.username())
                .email(request.email())
                .password(passwordEncoder.encode(request.password()))
                .role(UserRole.USER)
                .build();

        User saved = userRepository.save(user);

        return new UserResponse(
                saved.getPublicId(),
                saved.getUsername(),
                saved.getEmail(),
                saved.getRole()
        );
    }

    @Override
    public AuthResponse login(LoginRequest request) {

        User user = userRepository.findByUsername(request.username())
                .orElseThrow(() -> new UnauthorizedException(CommonString.INVALID_CREDENTIALS));


        if (!passwordEncoder.matches(request.password(), user.getPassword())) {
            throw new UnauthorizedException(CommonString.INVALID_CREDENTIALS);
        }

        if (user.getStatus() != Status.ACTIVE) {
            throw new UnauthorizedException("User account is not active");
        }

        return new AuthResponse("Login successful. Use Basic Auth header for further requests.");
    }

    @Override
    public UserResponse getCurrentUser(String username) {

        User user = userRepository.findByUsername(username)
                .orElseThrow(() -> new ResourceNotFoundException(CommonString.USER_NOT_fOUND));

        return new UserResponse(
                user.getPublicId(),
                user.getUsername(),
                user.getEmail(),
                user.getRole()
        );
    }
}