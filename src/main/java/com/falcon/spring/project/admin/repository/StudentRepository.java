package com.falcon.spring.project.admin.repository;

import com.falcon.spring.project.admin.entity.Student;
import com.falcon.spring.project.admin.enums.EnrollmentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;
import java.util.Optional;

public interface StudentRepository extends JpaRepository<Student, Long>, JpaSpecificationExecutor<Student> {

    @Query("""
            select s from Student s
            where s.deleted = false
              and s.enrollmentStatus = :status
            order by s.fullName asc
            """)
    List<Student> findByEnrollmentStatusOrderByFullNameAsc(@Param("status") EnrollmentStatus enrollmentStatus);

    @Query("""
            select s from Student s
            where s.deleted = false
            order by s.fullName asc
            """)
    List<Student> findAllActiveOrderByFullNameAsc();

    Optional<Student> findByIdAndDeletedFalse(Long id);

    Optional<Student> findByUserIdIgnoreCaseAndDeletedFalse(String userId);

    boolean existsByUserIdIgnoreCaseAndDeletedFalse(String userId);

    @Query("""
            select s from Student s
            where s.deleted = false
              and (
                    :search is null or :search = '' or
                    lower(s.fullName) like lower(concat('%', :search, '%')) or
                    lower(s.userId) like lower(concat('%', :search, '%')) or
                    lower(s.contactNumber) like lower(concat('%', :search, '%'))
              )
            """)
    Page<Student> searchActiveStudents(@Param("search") String search, Pageable pageable);
}
