package br.com.academicportal.service;

import br.com.academicportal.domain.entity.Course;
import br.com.academicportal.domain.enums.EnrollmentStatus;
import br.com.academicportal.domain.enums.Status;
import br.com.academicportal.dto.DashboardSummaryResponse;
import br.com.academicportal.dto.DashboardSummaryResponse.CourseOccupancyItem;
import br.com.academicportal.repository.CourseRepository;
import br.com.academicportal.repository.EnrollmentRepository;
import br.com.academicportal.repository.ProfessorRepository;
import br.com.academicportal.repository.StudentRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Comparator;
import java.util.List;

@Service
@Transactional(readOnly = true)
public class DashboardService {

    private static final List<EnrollmentStatus> ACTIVE_ENROLLMENT_STATUSES =
            List.of(EnrollmentStatus.ENROLLED, EnrollmentStatus.COMPLETED);

    private final StudentRepository studentRepository;
    private final ProfessorRepository professorRepository;
    private final CourseRepository courseRepository;
    private final EnrollmentRepository enrollmentRepository;

    public DashboardService(StudentRepository studentRepository,
                            ProfessorRepository professorRepository,
                            CourseRepository courseRepository,
                            EnrollmentRepository enrollmentRepository) {
        this.studentRepository = studentRepository;
        this.professorRepository = professorRepository;
        this.courseRepository = courseRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public DashboardSummaryResponse getSummary() {
        long activeStudents = studentRepository.countByStatus(Status.ACTIVE);
        long totalStudents = studentRepository.count();
        long activeProfessors = professorRepository.countByStatus(Status.ACTIVE);
        List<Course> activeCoursesList = courseRepository.findAllByStatus(Status.ACTIVE);
        long activeCourses = activeCoursesList.size();
        long activeEnrollments = enrollmentRepository.countByStatus(EnrollmentStatus.ENROLLED)
                + enrollmentRepository.countByStatus(EnrollmentStatus.COMPLETED);

        List<CourseOccupancyItem> courseItems = activeCoursesList.stream()
                .map(c -> {
                    long enrolled = enrollmentRepository.countByCourseIdAndStatusIn(c.getId(), ACTIVE_ENROLLMENT_STATUSES);
                    double rate = c.getMaxCapacity() > 0
                            ? Math.round((enrolled * 1000.0) / c.getMaxCapacity()) / 10.0
                            : 0.0;
                    return new CourseOccupancyItem(
                            c.getId(),
                            c.getCode(),
                            c.getTitle(),
                            c.getProfessor() != null ? c.getProfessor().getName() : "Sem professor",
                            enrolled,
                            c.getMaxCapacity(),
                            rate
                    );
                })
                .sorted(Comparator.comparingDouble(CourseOccupancyItem::occupancyRate).reversed())
                .toList();

        double averageOccupancyRate = courseItems.isEmpty()
                ? 0.0
                : Math.round(courseItems.stream().mapToDouble(CourseOccupancyItem::occupancyRate).average().orElse(0.0) * 10.0) / 10.0;

        BigDecimal rawAvgGrade = enrollmentRepository.findAverageGrade();
        BigDecimal averageGrade = rawAvgGrade != null
                ? rawAvgGrade.setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);

        return new DashboardSummaryResponse(
                activeStudents,
                totalStudents,
                activeProfessors,
                activeCourses,
                activeEnrollments,
                averageOccupancyRate,
                averageGrade,
                courseItems.stream().limit(6).toList()
        );
    }
}
