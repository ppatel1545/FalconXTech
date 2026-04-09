package com.falcon.spring.project.admin.controller;

import com.falcon.spring.project.admin.dto.StudentRequest;
import com.falcon.spring.project.admin.dto.StudentResponse;
import com.falcon.spring.project.admin.service.StudentService;
import com.falcon.spring.project.common.ApiResponse;
import com.falcon.spring.project.common.PageResponse;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@Validated
@RestController
@RequiredArgsConstructor
@RequestMapping({"/admin/students", "/api/admin/students"})
public class StudentController {

    private final StudentService studentService;

    @PostMapping
    public ResponseEntity<ApiResponse<StudentResponse>> createStudent(@Valid @RequestBody StudentRequest request) {
        StudentResponse response = studentService.createStudent(request);
        return ResponseEntity.status(201).body(ApiResponse.success("Student created successfully", response));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentResponse>> updateStudent(@PathVariable Long id, @Valid @RequestBody StudentRequest request) {
        StudentResponse response = studentService.updateStudent(id, request);
        return ResponseEntity.ok(ApiResponse.success("Student updated successfully", response));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse<Void>> deleteStudent(@PathVariable Long id) {
        studentService.deleteStudent(id);
        return ResponseEntity.ok(ApiResponse.success("Student deleted successfully"));
    }

    @GetMapping
    public ResponseEntity<ApiResponse<PageResponse<StudentResponse>>> getAllStudents(
            @RequestParam(defaultValue = "") String search,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int size
    ) {
        return ResponseEntity.ok(ApiResponse.success("Students fetched successfully", studentService.getAllStudents(search, page, size)));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse<StudentResponse>> getStudentById(@PathVariable Long id) {
        return ResponseEntity.ok(ApiResponse.success("Student fetched successfully", studentService.getStudentById(id)));
    }

    @GetMapping("/visited")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> getVisitedStudents() {
        return ResponseEntity.ok(ApiResponse.success("Visited students fetched successfully", studentService.getVisitedStudents()));
    }

    @GetMapping("/enrolled")
    public ResponseEntity<ApiResponse<List<StudentResponse>>> getEnrolledStudents() {
        return ResponseEntity.ok(ApiResponse.success("Enrolled students fetched successfully", studentService.getEnrolledStudents()));
    }

    @PatchMapping("/{id}/account-status")
    public ResponseEntity<ApiResponse<StudentResponse>> setAccountStatus(
            @PathVariable Long id,
            @RequestParam boolean enabled
    ) {
        return ResponseEntity.ok(ApiResponse.success(
                "Student account status updated successfully",
                studentService.setAccountEnabled(id, enabled)
        ));
    }
}
