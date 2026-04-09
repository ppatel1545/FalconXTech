package com.falcon.spring.project.admin.service.impl;

import com.falcon.spring.project.admin.dto.ProgressReportRequest;
import com.falcon.spring.project.admin.dto.ProgressReportResponse;
import com.falcon.spring.project.admin.entity.ProgressReport;
import com.falcon.spring.project.admin.entity.Student;
import com.falcon.spring.project.admin.mapper.ProgressReportMapper;
import com.falcon.spring.project.admin.repository.ProgressReportRepository;
import com.falcon.spring.project.admin.repository.StudentRepository;
import com.falcon.spring.project.admin.service.ProgressReportService;
import com.falcon.spring.project.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class ProgressReportServiceImpl implements ProgressReportService {

    private static final Logger log = LoggerFactory.getLogger(ProgressReportServiceImpl.class);

    private final ProgressReportRepository progressReportRepository;
    private final StudentRepository studentRepository;

    @Override
    public ProgressReportResponse addReport(ProgressReportRequest request) {
        Student student = findStudent(request.studentId());
        ProgressReport report = new ProgressReport();
        apply(report, student, request);
        ProgressReport saved = progressReportRepository.save(report);
        log.info("Added progress report for student {}", request.studentId());
        return ProgressReportMapper.toResponse(saved);
    }

    @Override
    public ProgressReportResponse updateReport(Long id, ProgressReportRequest request) {
        ProgressReport report = findReport(id);
        Student student = findStudent(request.studentId());
        apply(report, student, request);
        ProgressReport saved = progressReportRepository.save(report);
        log.info("Updated progress report with id {}", id);
        return ProgressReportMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public ProgressReportResponse getReportById(Long id) {
        return ProgressReportMapper.toResponse(findReport(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProgressReportResponse> getAllReports() {
        return progressReportRepository.findAllByOrderByExamDateDesc()
                .stream()
                .map(ProgressReportMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<ProgressReportResponse> getReportsByStudent(Long studentId) {
        findStudent(studentId);
        return progressReportRepository.findByStudent_IdOrderByExamDateDesc(studentId)
                .stream()
                .map(ProgressReportMapper::toResponse)
                .toList();
    }

    private void apply(ProgressReport report, Student student, ProgressReportRequest request) {
        report.setStudent(student);
        report.setSubject(request.subject().trim());
        report.setMarks(request.marks());
        String remarks = request.remarks() == null ? null : request.remarks().trim();
        report.setRemarks(remarks == null || remarks.isBlank() ? null : remarks);
        report.setExamDate(request.examDate());
    }

    private ProgressReport findReport(Long id) {
        return progressReportRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Progress report not found with id " + id));
    }

    private Student findStudent(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id " + studentId));
    }
}
