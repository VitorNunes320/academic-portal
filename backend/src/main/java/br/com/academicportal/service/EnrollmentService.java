package br.com.academicportal.service;

import br.com.academicportal.domain.entity.Course;
import br.com.academicportal.domain.entity.Enrollment;
import br.com.academicportal.domain.entity.Student;
import br.com.academicportal.domain.enums.EnrollmentStatus;
import br.com.academicportal.domain.enums.Status;
import br.com.academicportal.dto.EnrollmentGradeRequest;
import br.com.academicportal.dto.EnrollmentRequest;
import br.com.academicportal.dto.EnrollmentResponse;
import br.com.academicportal.exception.BusinessRuleException;
import br.com.academicportal.exception.DuplicateResourceException;
import br.com.academicportal.exception.ResourceNotFoundException;
import br.com.academicportal.repository.CourseRepository;
import br.com.academicportal.repository.EnrollmentRepository;
import br.com.academicportal.repository.StudentRepository;
import br.com.academicportal.repository.spec.EnrollmentSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class EnrollmentService {

    private static final List<EnrollmentStatus> ACTIVE_STATUSES =
            List.of(EnrollmentStatus.ENROLLED, EnrollmentStatus.COMPLETED);

    private final EnrollmentRepository enrollmentRepository;
    private final StudentRepository studentRepository;
    private final CourseRepository courseRepository;

    public EnrollmentService(EnrollmentRepository enrollmentRepository,
                             StudentRepository studentRepository,
                             CourseRepository courseRepository) {
        this.enrollmentRepository = enrollmentRepository;
        this.studentRepository = studentRepository;
        this.courseRepository = courseRepository;
    }

    public EnrollmentResponse enroll(EnrollmentRequest req) {
        Student student = studentRepository.findById(req.studentId())
                .orElseThrow(() -> ResourceNotFoundException.of("Student", req.studentId()));
        if (student.getStatus() != Status.ACTIVE) {
            throw new BusinessRuleException("Disabled student cannot be enrolled in a course");
        }

        Course course = courseRepository.findById(req.courseId())
                .orElseThrow(() -> ResourceNotFoundException.of("Course", req.courseId()));
        if (course.getStatus() != Status.ACTIVE) {
            throw new BusinessRuleException("Cannot enroll in a disabled course");
        }

        Optional<Enrollment> existingOpt = enrollmentRepository.findByStudentIdAndCourseId(student.getId(), course.getId());
        if (existingOpt.isPresent() && existingOpt.get().getStatus() != EnrollmentStatus.DROPPED) {
            throw new DuplicateResourceException("Student is already enrolled in this course");
        }

        long currentEnrolled = enrollmentRepository.countByCourseIdAndStatusIn(course.getId(), ACTIVE_STATUSES);
        if (currentEnrolled >= course.getMaxCapacity()) {
            throw new BusinessRuleException("Course has reached its maximum capacity of " + course.getMaxCapacity() + " students");
        }

        Enrollment enrollment;
        if (existingOpt.isPresent()) {
            enrollment = existingOpt.get();
            enrollment.setStatus(EnrollmentStatus.ENROLLED);
            enrollment.setGrade(null);
        } else {
            enrollment = new Enrollment(student, course);
        }

        return EnrollmentResponse.from(enrollmentRepository.save(enrollment));
    }

    @Transactional(readOnly = true)
    public Page<EnrollmentResponse> findAll(Long courseId, Long studentId, EnrollmentStatus status, Pageable pageable) {
        return enrollmentRepository.findAll(EnrollmentSpecifications.filter(courseId, studentId, status), pageable)
                .map(EnrollmentResponse::from);
    }

    public EnrollmentResponse updateGrade(Long id, EnrollmentGradeRequest req) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Enrollment", id));
        if (enrollment.getStatus() == EnrollmentStatus.DROPPED) {
            throw new BusinessRuleException("Cannot assign a grade to a dropped enrollment");
        }
        enrollment.setGrade(req.grade());
        if (req.status() != null && req.status() != EnrollmentStatus.DROPPED) {
            enrollment.setStatus(req.status());
        }
        return EnrollmentResponse.from(enrollmentRepository.save(enrollment));
    }

    public void drop(Long id) {
        Enrollment enrollment = enrollmentRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Enrollment", id));
        enrollment.setStatus(EnrollmentStatus.DROPPED);
        enrollmentRepository.save(enrollment);
    }
}
