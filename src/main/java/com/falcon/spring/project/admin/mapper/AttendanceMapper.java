package com.falcon.spring.project.admin.mapper;

import com.falcon.spring.project.admin.dto.AttendanceResponse;
import com.falcon.spring.project.admin.entity.Attendance;

public final class AttendanceMapper {

    private AttendanceMapper() {
    }

    public static AttendanceResponse toResponse(Attendance attendance) {
        return new AttendanceResponse(
                attendance.getId(),
                attendance.getStudent().getId(),
                attendance.getStudent().getFullName(),
                attendance.getDate(),
                attendance.getStatus(),
                attendance.getCreatedAt(),
                attendance.getUpdatedAt()
        );
    }
}
