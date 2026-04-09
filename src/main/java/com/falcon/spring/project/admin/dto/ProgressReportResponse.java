package com.falcon.spring.project.admin.dto;

import java.time.LocalDate;
import java.time.LocalDateTime;

public record ProgressReportResponse(
        Long id,
        Long studentId,
        String studentName,
        String subject,
        Integer marks,
        String remarks,
        LocalDate examDate,
        LocalDateTime createdAt,
        LocalDateTime updatedAt
) {
}
