package com.falcon.spring.project.admin.dto;

import com.falcon.spring.project.admin.enums.AttendanceStatus;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

public record AttendanceRequest(
        @NotNull(message = "Student id is required")
        Long studentId,

        @NotNull(message = "Date is required")
        LocalDate date,

        @NotNull(message = "Attendance status is required")
        AttendanceStatus status
) {
}
