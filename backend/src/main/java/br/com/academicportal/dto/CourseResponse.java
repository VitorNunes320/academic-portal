package br.com.academicportal.dto;

import br.com.academicportal.domain.entity.Course;
import br.com.academicportal.domain.enums.Status;

import java.time.Instant;

public record CourseResponse(
        Long id,
        String code,
        String title,
        String description,
        Integer credits,
        Integer maxCapacity,
        long enrolledCount,
        long availableSeats,
        double occupancyRate,
        String semester,
        Status status,
        Long professorId,
        String professorName,
        Instant createdAt,
        Instant updatedAt
) {
    public static CourseResponse from(Course c, long enrolledCount) {
        long available = Math.max(0, c.getMaxCapacity() - enrolledCount);
        double rate = c.getMaxCapacity() > 0
                ? Math.round((enrolledCount * 1000.0) / c.getMaxCapacity()) / 10.0
                : 0.0;
        return new CourseResponse(
                c.getId(),
                c.getCode(),
                c.getTitle(),
                c.getDescription(),
                c.getCredits(),
                c.getMaxCapacity(),
                enrolledCount,
                available,
                rate,
                c.getSemester(),
                c.getStatus(),
                c.getProfessor() != null ? c.getProfessor().getId() : null,
                c.getProfessor() != null ? c.getProfessor().getName() : null,
                c.getCreatedAt(),
                c.getUpdatedAt()
        );
    }
}
