package com.falcon.spring.project.admin.service.impl;

import com.falcon.spring.project.admin.dto.StudentRequest;
import com.falcon.spring.project.admin.dto.StudentResponse;
import com.falcon.spring.project.admin.entity.Student;
import com.falcon.spring.project.admin.enums.EnrollmentStatus;
import com.falcon.spring.project.admin.mapper.StudentMapper;
import com.falcon.spring.project.admin.repository.AttendanceRepository;
import com.falcon.spring.project.admin.repository.ProgressReportRepository;
import com.falcon.spring.project.admin.repository.StudentRepository;
import com.falcon.spring.project.admin.service.StudentService;
import com.falcon.spring.project.common.PageResponse;
import com.falcon.spring.project.exception.BadRequestException;
import com.falcon.spring.project.exception.ResourceNotFoundException;
import com.falcon.spring.project.exception.UserAlreadyExistsException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class StudentServiceImpl implements StudentService {

    private static final Logger log = LoggerFactory.getLogger(StudentServiceImpl.class);

    private final StudentRepository studentRepository;
    private final AttendanceRepository attendanceRepository;
    private final ProgressReportRepository progressReportRepository;
    private final PasswordEncoder passwordEncoder;

    @Override
    public StudentResponse createStudent(StudentRequest request) {
        validateUniqueUserId(request.userId(), null);
        validatePassword(request.password(), true);
        Student student = StudentMapper.toEntity(request);
        student.setAccountEnabled(true);
        student.setDeleted(false);
        student.setDeletedAt(null);
        StudentMapper.applyPassword(student, passwordEncoder.encode(request.password().trim()));
        Student saved = studentRepository.save(student);
        log.info("Created student with id {}", saved.getId());
        return StudentMapper.toResponse(saved);
    }

    @Override
    public StudentResponse updateStudent(Long id, StudentRequest request) {
        Student student = findStudentEntity(id);
        validateUniqueUserId(request.userId(), id);
        validatePassword(request.password(), false);
        StudentMapper.apply(student, request);
        if (request.password() != null && !request.password().isBlank()) {
            StudentMapper.applyPassword(student, passwordEncoder.encode(request.password().trim()));
        }
        Student saved = studentRepository.save(student);
        log.info("Updated student with id {}", saved.getId());
        return StudentMapper.toResponse(saved);
    }

    @Override
    public void deleteStudent(Long id) {
        Student student = findStudentEntity(id);
        attendanceRepository.deleteAll(attendanceRepository.findByStudent_IdOrderByDateDesc(id));
        progressReportRepository.deleteAll(progressReportRepository.findByStudent_IdOrderByExamDateDesc(id));
        student.setDeleted(true);
        student.setDeletedAt(LocalDateTime.now());
        student.setAccountEnabled(false);
        studentRepository.save(student);
        log.info("Deleted student with id {}", id);
    }

    @Override
    @Transactional(readOnly = true)
    public PageResponse<StudentResponse> getAllStudents(String search, int page, int size) {
        int safePage = Math.max(page, 0);
        int safeSize = Math.max(size, 1);
        Pageable pageable = PageRequest.of(safePage, safeSize, Sort.by(Sort.Direction.ASC, "fullName"));
        Page<StudentResponse> students = studentRepository.searchActiveStudents(search == null ? "" : search.trim(), pageable)
                .map(StudentMapper::toResponse);
        return new PageResponse<>(
                students.getContent(),
                students.getNumber(),
                students.getSize(),
                students.getTotalElements(),
                students.getTotalPages(),
                students.isLast()
        );
    }

    @Override
    @Transactional(readOnly = true)
    public StudentResponse getStudentById(Long id) {
        return StudentMapper.toResponse(findStudentEntity(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> getVisitedStudents() {
        return studentRepository.findByEnrollmentStatusOrderByFullNameAsc(EnrollmentStatus.VISITED)
                .stream()
                .map(StudentMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<StudentResponse> getEnrolledStudents() {
        return studentRepository.findByEnrollmentStatusOrderByFullNameAsc(EnrollmentStatus.ENROLLED)
                .stream()
                .map(StudentMapper::toResponse)
                .toList();
    }

    @Override
    public StudentResponse setAccountEnabled(Long id, boolean enabled) {
        Student student = findStudentEntity(id);
        student.setAccountEnabled(enabled);
        Student saved = studentRepository.save(student);
        log.info("Account status changed for student {} to {}", id, enabled);
        return StudentMapper.toResponse(saved);
    }

    private Student findStudentEntity(Long id) {
        return studentRepository.findByIdAndDeletedFalse(id)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id " + id));
    }

    private void validateUniqueUserId(String userId, Long currentStudentId) {
        studentRepository.findByUserIdIgnoreCaseAndDeletedFalse(userId.trim())
                .ifPresent(existing -> {
                    if (currentStudentId == null || !existing.getId().equals(currentStudentId)) {
                        throw new UserAlreadyExistsException("User ID already exists");
                    }
                });
    }

    private void validatePassword(String password, boolean required) {
        if (password == null || password.isBlank()) {
            if (required) {
                throw new BadRequestException("Password is required");
            }
            return;
        }

        if (password.trim().length() < 6) {
            throw new BadRequestException("Password must be at least 6 characters");
        }
    }
}
