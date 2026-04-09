package com.falcon.spring.project.admin.service.impl;

import com.falcon.spring.project.admin.dto.StudentRequest;
import com.falcon.spring.project.admin.entity.Student;
import com.falcon.spring.project.admin.enums.EnrollmentStatus;
import com.falcon.spring.project.admin.repository.AttendanceRepository;
import com.falcon.spring.project.admin.repository.ProgressReportRepository;
import com.falcon.spring.project.admin.repository.StudentRepository;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDate;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class StudentServiceImplTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private AttendanceRepository attendanceRepository;

    @Mock
    private ProgressReportRepository progressReportRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private StudentServiceImpl studentService;

    @Test
    void createStudentShouldPersistStudent() {
        StudentRequest request = new StudentRequest(
                "rahul01",
                "secret12",
                "Aarav Sharma",
                LocalDate.of(2007, 4, 5),
                "Male",
                "9999999999",
                "8888888888",
                "Indore",
                EnrollmentStatus.VISITED
        );

        when(studentRepository.findByUserIdIgnoreCaseAndDeletedFalse("rahul01")).thenReturn(Optional.empty());
        when(passwordEncoder.encode("secret12")).thenReturn("{bcrypt}secret12");
        when(studentRepository.save(org.mockito.ArgumentMatchers.any(Student.class))).thenAnswer(invocation -> {
            Student student = invocation.getArgument(0);
            student.setId(1L);
            return student;
        });

        var response = studentService.createStudent(request);

        ArgumentCaptor<Student> captor = ArgumentCaptor.forClass(Student.class);
        verify(studentRepository).save(captor.capture());
        assertThat(captor.getValue().getFullName()).isEqualTo("Aarav Sharma");
        assertThat(captor.getValue().getUserId()).isEqualTo("rahul01");
        assertThat(captor.getValue().getPasswordHash()).isEqualTo("{bcrypt}secret12");
        assertThat(response.id()).isEqualTo(1L);
        assertThat(response.userId()).isEqualTo("rahul01");
        assertThat(response.enrollmentStatus()).isEqualTo(EnrollmentStatus.VISITED);
    }
}
