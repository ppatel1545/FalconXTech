package com.falcon.spring.project.admin.repository;

import com.falcon.spring.project.admin.entity.Attendance;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

public interface AttendanceRepository extends JpaRepository<Attendance, Long> {

    @Query("select a from Attendance a join fetch a.student s where a.date = :date order by s.fullName asc")
    List<Attendance> findByDateOrderByStudentFullNameAsc(@Param("date") LocalDate date);

    List<Attendance> findByStudent_IdOrderByDateDesc(Long studentId);

    Optional<Attendance> findByStudent_IdAndDate(Long studentId, LocalDate date);
}
