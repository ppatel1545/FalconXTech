package com.falcon.spring.project.auth.controller;

import com.falcon.spring.project.auth.dto.LoginRequestDTO;
import com.falcon.spring.project.auth.dto.LoginResponseDTO;
import com.falcon.spring.project.auth.service.AuthService;
import com.falcon.spring.project.common.ApiResponse;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping({"/auth/student", "/api/auth/student"})
public class AuthController {

    private final AuthService authService;

    @PostMapping("/login")
    public ResponseEntity<ApiResponse<LoginResponseDTO>> loginStudent(@Valid @RequestBody LoginRequestDTO request, HttpSession session) {
        return ResponseEntity.ok(ApiResponse.success("Login successful", authService.loginStudent(request, session)));
    }

    @PostMapping("/logout")
    public ResponseEntity<ApiResponse<LoginResponseDTO>> logoutStudent(HttpSession session) {
        return ResponseEntity.ok(ApiResponse.success("Logout successful", authService.logoutStudent(session)));
    }
}
