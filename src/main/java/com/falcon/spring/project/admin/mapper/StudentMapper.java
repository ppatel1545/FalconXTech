package com.falcon.spring.project.admin.mapper;

import com.falcon.spring.project.admin.dto.StudentRequest;
import com.falcon.spring.project.admin.dto.StudentResponse;
import com.falcon.spring.project.admin.entity.Student;

public final class StudentMapper {

    private StudentMapper() {
    }

    public static Student toEntity(StudentRequest request) {
        Student student = new Student();
        apply(student, request);
        return student;
    }

    public static void apply(Student student, StudentRequest request) {
        student.setUserId(request.userId().trim());
        student.setFullName(request.fullName().trim());
        student.setDateOfBirth(request.dateOfBirth());
        student.setGender(request.gender().trim());
        student.setContactNumber(request.contactNumber().trim());
        String parentContact = request.parentContactNumber() == null ? null : request.parentContactNumber().trim();
        student.setParentContactNumber(parentContact == null || parentContact.isBlank() ? null : parentContact);
        student.setAddress(request.address().trim());
        student.setEnrollmentStatus(request.enrollmentStatus());
    }

    public static void applyPassword(Student student, String passwordHash) {
        student.setPasswordHash(passwordHash);
    }

    public static StudentResponse toResponse(Student student) {
        return new StudentResponse(
                student.getId(),
                student.getUserId(),
                student.getFullName(),
                student.getDateOfBirth(),
                student.getGender(),
                student.getContactNumber(),
                student.getParentContactNumber(),
                student.getAddress(),
                student.getEnrollmentStatus(),
                student.isAccountEnabled(),
                student.isDeleted(),
                student.getCreatedAt(),
                student.getUpdatedAt()
        );
    }
}
