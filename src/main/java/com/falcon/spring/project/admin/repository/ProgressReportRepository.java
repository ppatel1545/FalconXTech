package com.falcon.spring.project.admin.repository;

import com.falcon.spring.project.admin.entity.ProgressReport;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface ProgressReportRepository extends JpaRepository<ProgressReport, Long> {

    List<ProgressReport> findByStudent_IdOrderByExamDateDesc(Long studentId);

    List<ProgressReport> findAllByOrderByExamDateDesc();
}
