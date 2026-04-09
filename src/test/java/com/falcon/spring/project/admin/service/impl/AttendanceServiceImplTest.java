package com.falcon.spring.project.admin.service.impl;

import com.falcon.spring.project.admin.dto.AttendanceRequest;
import com.falcon.spring.project.admin.entity.Attendance;
import com.falcon.spring.project.admin.entity.Student;
import com.falcon.spring.project.admin.enums.AttendanceStatus;
import com.falcon.spring.project.admin.enums.EnrollmentStatus;
import com.falcon.spring.project.admin.repository.AttendanceRepository;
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
class AttendanceServiceImplTest {

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private StudentRepository studentRepository;

    @InjectMocks
    private AttendanceServiceImpl attendanceService;

    @Test
    void markAttendanceShouldCreateAttendanceWhenMissing() {
        Student student = new Student();
        student.setId(11L);
        student.setFullName("Riya");
        student.setEnrollmentStatus(EnrollmentStatus.ENROLLED);

        AttendanceRequest request = new AttendanceRequest(11L, LocalDate.of(2026, 4, 9), AttendanceStatus.PRESENT);

        when(studentRepository.findById(11L)).thenReturn(Optional.of(student));
        when(attendanceRepository.findByStudent_IdAndDate(11L, request.date())).thenReturn(Optional.empty());
        when(attendanceRepository.save(org.mockito.ArgumentMatchers.any(Attendance.class))).thenAnswer(invocation -> {
            Attendance attendance = invocation.getArgument(0);
            attendance.setId(7L);
            return attendance;
        });

        var response = attendanceService.markAttendance(request);

        assertThat(response.id()).isEqualTo(7L);
        assertThat(response.studentId()).isEqualTo(11L);
        assertThat(response.status()).isEqualTo(AttendanceStatus.PRESENT);
    }
}
