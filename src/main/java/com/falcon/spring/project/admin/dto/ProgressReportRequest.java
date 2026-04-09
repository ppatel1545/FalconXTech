package com.falcon.spring.project.admin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PastOrPresent;
import jakarta.validation.constraints.Size;

import java.time.LocalDate;

import static com.falcon.spring.project.util.AppConstants.MAX_REMARKS_LENGTH;
import static com.falcon.spring.project.util.AppConstants.MAX_SUBJECT_LENGTH;

public record ProgressReportRequest(
        @NotNull(message = "Student id is required")
        Long studentId,

        @NotBlank(message = "Subject is required")
        @Size(max = MAX_SUBJECT_LENGTH, message = "Subject is too long")
        String subject,

        @NotNull(message = "Marks are required")
        @Min(value = 0, message = "Marks must be at least 0")
        @Max(value = 100, message = "Marks must be at most 100")
        Integer marks,

        @Size(max = MAX_REMARKS_LENGTH, message = "Remarks are too long")
        String remarks,

        @NotNull(message = "Exam date is required")
        @PastOrPresent(message = "Exam date cannot be in the future")
        LocalDate examDate
) {
}
