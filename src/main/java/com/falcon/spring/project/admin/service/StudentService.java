package com.falcon.spring.project.admin.service;

import com.falcon.spring.project.admin.dto.StudentRequest;
import com.falcon.spring.project.admin.dto.StudentResponse;
import com.falcon.spring.project.common.PageResponse;

import java.util.List;

public interface StudentService {

    StudentResponse createStudent(StudentRequest request);

    StudentResponse updateStudent(Long id, StudentRequest request);

    void deleteStudent(Long id);

    PageResponse<StudentResponse> getAllStudents(String search, int page, int size);

    StudentResponse getStudentById(Long id);

    List<StudentResponse> getVisitedStudents();

    List<StudentResponse> getEnrolledStudents();

    StudentResponse setAccountEnabled(Long id, boolean enabled);
}
