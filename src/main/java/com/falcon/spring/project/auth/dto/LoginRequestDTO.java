package com.falcon.spring.project.auth.dto;

import jakarta.validation.constraints.NotBlank;

public record LoginRequestDTO(
        @NotBlank(message = "User ID is required")
        String userId,

        @NotBlank(message = "Password is required")
        String password
) {
}
