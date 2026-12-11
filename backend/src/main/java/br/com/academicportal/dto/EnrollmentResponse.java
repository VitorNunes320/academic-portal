package br.com.academicportal.dto;

import br.com.academicportal.domain.entity.Enrollment;
import br.com.academicportal.domain.enums.EnrollmentStatus;

import java.math.BigDecimal;
import java.time.Instant;

public record EnrollmentResponse(
        Long id,
        Long studentId,
        String studentName,
        String studentNumber,
        Long courseId,
        String courseCode,
        String courseTitle,
        EnrollmentStatus status,
        BigDecimal grade,
        Instant enrolledAt,
        Instant updatedAt
) {
    public static EnrollmentResponse from(Enrollment e) {
        return new EnrollmentResponse(
                e.getId(),
                e.getStudent().getId(),
                e.getStudent().getName(),
                e.getStudent().getStudentNumber(),
                e.getCourse().getId(),
                e.getCourse().getCode(),
                e.getCourse().getTitle(),
                e.getStatus(),
                e.getGrade(),
                e.getEnrolledAt(),
                e.getUpdatedAt()
        );
    }
}
