package com.falcon.spring.project.auth.service.impl;

import com.falcon.spring.project.admin.entity.Student;
import com.falcon.spring.project.admin.repository.StudentRepository;
import com.falcon.spring.project.auth.dto.LoginRequestDTO;
import jakarta.servlet.http.HttpSession;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class AuthServiceImplTest {

    @Mock
    private StudentRepository studentRepository;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private HttpSession session;

    @InjectMocks
    private AuthServiceImpl authService;

    @Test
    void loginStudentShouldStoreStudentIdInSession() {
        Student student = new Student();
        student.setId(10L);
        student.setUserId("student01");
        student.setFullName("Ravi");
        student.setPasswordHash("{bcrypt}hash");
        student.setAccountEnabled(true);

        when(studentRepository.findByUserIdIgnoreCaseAndDeletedFalse("student01")).thenReturn(Optional.of(student));
        when(passwordEncoder.matches("secret12", "{bcrypt}hash")).thenReturn(true);

        var response = authService.loginStudent(new LoginRequestDTO("student01", "secret12"), session);

        verify(session).setAttribute(AuthServiceImpl.STUDENT_SESSION_KEY, 10L);
        assertThat(response.success()).isTrue();
        assertThat(response.userId()).isEqualTo("student01");
        assertThat(response.fullName()).isEqualTo("Ravi");
    }
}
