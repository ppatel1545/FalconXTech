package com.falcon.spring.project.auth.dto;

public record LoginResponseDTO(
        boolean success,
        String message,
        Long studentId,
        String userId,
        String fullName
) {
}
