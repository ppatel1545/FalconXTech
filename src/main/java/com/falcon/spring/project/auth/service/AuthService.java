package com.falcon.spring.project.auth.service;

import com.falcon.spring.project.auth.dto.LoginRequestDTO;
import com.falcon.spring.project.auth.dto.LoginResponseDTO;
import jakarta.servlet.http.HttpSession;

public interface AuthService {

    LoginResponseDTO loginStudent(LoginRequestDTO request, HttpSession session);

    LoginResponseDTO logoutStudent(HttpSession session);
}
