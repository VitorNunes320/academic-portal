package br.com.academicportal.repository;

import br.com.academicportal.domain.entity.Enrollment;
import br.com.academicportal.domain.enums.EnrollmentStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface EnrollmentRepository extends JpaRepository<Enrollment, Long>, JpaSpecificationExecutor<Enrollment> {

    Optional<Enrollment> findByStudentIdAndCourseId(Long studentId, Long courseId);

    long countByCourseIdAndStatusIn(Long courseId, List<EnrollmentStatus> statuses);

    long countByStatus(EnrollmentStatus status);

    Page<Enrollment> findAllByCourseId(Long courseId, Pageable pageable);

    Page<Enrollment> findAllByStudentId(Long studentId, Pageable pageable);

    @Query("SELECT AVG(e.grade) FROM Enrollment e WHERE e.grade IS NOT NULL AND e.status <> 'DROPPED'")
    BigDecimal findAverageGrade();
}
