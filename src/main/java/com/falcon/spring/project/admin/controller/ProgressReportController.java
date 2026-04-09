package com.falcon.spring.project.admin.controller;

import com.falcon.spring.project.admin.dto.ProgressReportRequest;
import com.falcon.spring.project.admin.dto.ProgressReportResponse;
import com.falcon.spring.project.admin.service.ProgressReportService;
import com.falcon.spring.project.common.ApiResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping("/api/admin/reports")
public class ProgressReportController {

    private final ProgressReportService progressReportService;

    @PostMapping
    public ResponseEntity<ApiResponse<ProgressReportResponse>> addReport(@Valid @RequestBody ProgressReportRequest request) {
        ProgressReportResponse response = progressReportService.addReport(request);
        return ResponseEntity.status(201).body(ApiResponse.success("Progress report created successfully", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<ProgressReportResponse>> updateReport(@PathVariable Long id, @Valid @RequestBody ProgressReportRequest request) {
        ProgressReportResponse response = progressReportService.updateReport(id, request);
        return ResponseEntity.ok(ApiResponse.success("Progress report updated successfully", response));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<ProgressReportResponse>> getReportById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Progress report fetched successfully", progressReportService.getReportById(id)));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<List<ProgressReportResponse>>> getAllReports() {
        return ResponseEntity.ok(ApiResponse.success("Progress reports fetched successfully", progressReportService.getAllReports()));
    }

    @GetMapping("/student/{studentId}")
    public ResponseEntity<ApiResponse<List<ProgressReportResponse>>> getReportsByStudent(@PathVariable Long studentId) {
        return ResponseEntity.ok(ApiResponse.success("Progress reports fetched successfully", progressReportService.getReportsByStudent(studentId)));
    }
}
