package com.falcon.spring.project.admin.service;

import com.falcon.spring.project.admin.dto.ProgressReportRequest;
import com.falcon.spring.project.admin.dto.ProgressReportResponse;

import java.util.List;

public interface ProgressReportService {

    ProgressReportResponse addReport(ProgressReportRequest request);

    ProgressReportResponse updateReport(Long id, ProgressReportRequest request);

    ProgressReportResponse getReportById(Long id);

    List<ProgressReportResponse> getAllReports();

    List<ProgressReportResponse> getReportsByStudent(Long studentId);
}
