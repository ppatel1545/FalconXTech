package com.falcon.spring.project.admin.dto;

import com.falcon.spring.project.admin.enums.AttendanceStatus;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record AttendanceResponse(
        Long id,
        Long studentId,
        String studentName,
        LocalDate date,
        AttendanceStatus status,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
