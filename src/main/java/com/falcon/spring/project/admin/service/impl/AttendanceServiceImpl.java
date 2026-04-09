package com.falcon.spring.project.admin.service.impl;

import com.falcon.spring.project.admin.dto.AttendanceRequest;
import com.falcon.spring.project.admin.dto.AttendanceResponse;
import com.falcon.spring.project.admin.entity.Attendance;
import com.falcon.spring.project.admin.entity.Student;
import com.falcon.spring.project.admin.mapper.AttendanceMapper;
import com.falcon.spring.project.admin.repository.AttendanceRepository;
import com.falcon.spring.project.admin.repository.StudentRepository;
import com.falcon.spring.project.admin.service.AttendanceService;
import com.falcon.spring.project.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@RequiredArgsConstructor
@Transactional
public class AttendanceServiceImpl implements AttendanceService {

    private static final Logger log = LoggerFactory.getLogger(AttendanceServiceImpl.class);

    private final AttendanceRepository attendanceRepository;
    private final StudentRepository studentRepository;

    @Override
    public AttendanceResponse markAttendance(AttendanceRequest request) {
        Student student = findStudent(request.studentId());
        Attendance attendance = attendanceRepository.findByStudent_IdAndDate(request.studentId(), request.date())
                .orElseGet(Attendance::new);
        attendance.setStudent(student);
        attendance.setDate(request.date());
        attendance.setStatus(request.status());
        Attendance saved = attendanceRepository.save(attendance);
        log.info("Marked attendance for student {} on {}", request.studentId(), request.date());
        return AttendanceMapper.toResponse(saved);
    }

    @Override
    public AttendanceResponse updateAttendance(Long id, AttendanceRequest request) {
        Attendance attendance = findAttendance(id);
        Student student = findStudent(request.studentId());
        attendance.setStudent(student);
        attendance.setDate(request.date());
        attendance.setStatus(request.status());
        Attendance saved = attendanceRepository.save(attendance);
        log.info("Updated attendance with id {}", id);
        return AttendanceMapper.toResponse(saved);
    }

    @Override
    @Transactional(readOnly = true)
    public AttendanceResponse getAttendanceById(Long id) {
        return AttendanceMapper.toResponse(findAttendance(id));
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAttendanceByDate(LocalDate date) {
        return attendanceRepository.findByDateOrderByStudentFullNameAsc(date)
                .stream()
                .map(AttendanceMapper::toResponse)
                .toList();
    }

    @Override
    @Transactional(readOnly = true)
    public List<AttendanceResponse> getAttendanceByStudent(Long studentId) {
        findStudent(studentId);
        return attendanceRepository.findByStudent_IdOrderByDateDesc(studentId)
                .stream()
                .map(AttendanceMapper::toResponse)
                .toList();
    }

    private Attendance findAttendance(Long id) {
        return attendanceRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attendance not found with id " + id));
    }

    private Student findStudent(Long studentId) {
        return studentRepository.findById(studentId)
                .orElseThrow(() -> new ResourceNotFoundException("Student not found with id " + studentId));
    }
}
