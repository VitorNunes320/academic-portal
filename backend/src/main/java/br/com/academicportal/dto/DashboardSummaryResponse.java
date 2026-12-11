package br.com.academicportal.dto;

import java.math.BigDecimal;
import java.util.List;

public record DashboardSummaryResponse(
        long activeStudents,
        long totalStudents,
        long activeProfessors,
        long activeCourses,
        long activeEnrollments,
        double averageOccupancyRate,
        BigDecimal averageGrade,
        List<CourseOccupancyItem> topCourses
) {
    public record CourseOccupancyItem(
            Long id,
            String code,
            String title,
            String professorName,
            long enrolledCount,
            int maxCapacity,
            double occupancyRate
    ) {}
}
