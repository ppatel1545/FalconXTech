package com.falcon.spring.project.admin.dto;

import com.falcon.spring.project.admin.enums.EnrollmentStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record StudentResponse(
        Long id,
        String userId,
        String fullName,
        LocalDate dateOfBirth,
        String gender,
        String contactNumber,
        String parentContactNumber,
        String address,
        EnrollmentStatus enrollmentStatus,
        boolean accountEnabled,
        boolean deleted,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
