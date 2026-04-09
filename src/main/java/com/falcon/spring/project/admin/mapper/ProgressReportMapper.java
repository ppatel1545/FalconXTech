package com.falcon.spring.project.admin.mapper;

import com.falcon.spring.project.admin.dto.ProgressReportResponse;
import com.falcon.spring.project.admin.entity.ProgressReport;

public final class ProgressReportMapper {

    private ProgressReportMapper() {
    }

    public static ProgressReportResponse toResponse(ProgressReport report) {
        return new ProgressReportResponse(
                report.getId(),
                report.getStudent().getId(),
                report.getStudent().getFullName(),
                report.getSubject(),
                report.getMarks(),
                report.getRemarks(),
                report.getExamDate(),
                report.getCreatedAt(),
                report.getUpdatedAt()
        );
    }
}
