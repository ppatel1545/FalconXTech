package com.falcon.spring.project.auth.service.impl;

import com.falcon.spring.project.admin.entity.Student;
import com.falcon.spring.project.admin.repository.StudentRepository;
import com.falcon.spring.project.auth.dto.LoginRequestDTO;
import com.falcon.spring.project.auth.dto.LoginResponseDTO;
import com.falcon.spring.project.auth.service.AuthService;
import com.falcon.spring.project.exception.InvalidCredentialsException;
import jakarta.servlet.http.HttpSession;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
@RequiredArgsConstructor
@Transactional
public class AuthServiceImpl implements AuthService {

    public static final String STUDENT_SESSION_KEY = "STUDENT_SESSION";
    private static final Logger log = LoggerFactory.getLogger(AuthServiceImpl.class);

    private final StudentRepository studentRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public LoginResponseDTO loginStudent(LoginRequestDTO request, HttpSession session) {
        Student student = studentRepository.findByUserIdIgnoreCaseAndDeletedFalse(request.userId().trim())
                .orElseThrow(() -> new InvalidCredentialsException("Invalid user ID or password"));

        if (!student.isAccountEnabled()) {
            throw new InvalidCredentialsException("Student account is disabled");
        }

        if (!passwordEncoder.matches(request.password(), student.getPasswordHash())) {
            throw new InvalidCredentialsException("Invalid user ID or password");
        }

        session.setAttribute(STUDENT_SESSION_KEY, student.getId());
        log.info("Student logged in with userId {}", student.getUserId());
        return new LoginResponseDTO(true, "Login successful", student.getId(), student.getUserId(), student.getFullName());
    }

    @Override
    public LoginResponseDTO logoutStudent(HttpSession session) {
        session.invalidate();
        return new LoginResponseDTO(true, "Logout successful", null, null, null);
    }
}
