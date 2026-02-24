package com.krishnkant.expensetracker.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;

public record RegisterRequest(

        @NotBlank
        @Size(min = 4, max = 50)
        @Schema(example = "rahul")
        String username,

        @NotBlank
        @Email
        @Schema(example = "rahul@test.com")
        String email,

        @NotBlank
        @Size(min = 6, max = 100)
        @Schema(example = "123456")
        String password
) {}