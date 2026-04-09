package com.falcon.spring.project.admin.service.impl;

import com.falcon.spring.project.admin.dto.ProgressReportRequest;
import com.falcon.spring.project.admin.entity.ProgressReport;
import com.falcon.spring.project.admin.entity.Student;
import com.falcon.spring.project.admin.enums.EnrollmentStatus;
import com.falcon.spring.project.admin.repository.ProgressReportRepository;
import com.falcon.spring.project.admin.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProgressReportServiceImplTest {

    @Mock
    private ProgressReportRepository progressReportRepository;

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private ProgressReportServiceImpl progressReportService;

    @Test
    void addReportShouldPersistReport() {
        Student student = new Student();
        student.setId(21L);
        student.setFullName("Kabir");
        student.setEnrollmentStatus(EnrollmentStatus.ENROLLED);

        ProgressReportRequest request = new ProgressReportRequest(
                21L,
                "Mathematics",
                91,
                "Strong performance",
                LocalDate.of(2026, 4, 9)
        );

        when(studentRepository.findById(21L)).thenReturn(Optional.of(student));
        when(progressReportRepository.save(org.mockito.ArgumentMatchers.any(ProgressReport.class))).thenAnswer(invocation -> {
            ProgressReport report = invocation.getArgument(0);
            report.setId(31L);
            return report;
        });

        var response = progressReportService.addReport(request);

        assertThat(response.id()).isEqualTo(31L);
        assertThat(response.studentId()).isEqualTo(21L);
        assertThat(response.subject()).isEqualTo("Mathematics");
        assertThat(response.marks()).isEqualTo(91);
    }
}
