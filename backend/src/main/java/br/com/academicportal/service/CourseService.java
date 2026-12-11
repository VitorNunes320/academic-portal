package br.com.academicportal.service;

import br.com.academicportal.domain.entity.Course;
import br.com.academicportal.domain.entity.Professor;
import br.com.academicportal.domain.enums.EnrollmentStatus;
import br.com.academicportal.domain.enums.Status;
import br.com.academicportal.dto.CourseRequest;
import br.com.academicportal.dto.CourseResponse;
import br.com.academicportal.exception.BusinessRuleException;
import br.com.academicportal.exception.DuplicateResourceException;
import br.com.academicportal.exception.ResourceNotFoundException;
import br.com.academicportal.repository.CourseRepository;
import br.com.academicportal.repository.EnrollmentRepository;
import br.com.academicportal.repository.ProfessorRepository;
import br.com.academicportal.repository.spec.CourseSpecifications;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class CourseService {

    private static final List<EnrollmentStatus> ACTIVE_ENROLLMENT_STATUSES =
            List.of(EnrollmentStatus.ENROLLED, EnrollmentStatus.COMPLETED);

    private final CourseRepository courseRepository;
    private final ProfessorRepository professorRepository;
    private final EnrollmentRepository enrollmentRepository;

    public CourseService(CourseRepository courseRepository,
                         ProfessorRepository professorRepository,
                         EnrollmentRepository enrollmentRepository) {
        this.courseRepository = courseRepository;
        this.professorRepository = professorRepository;
        this.enrollmentRepository = enrollmentRepository;
    }

    public CourseResponse create(CourseRequest req) {
        String code = req.code().trim().toUpperCase();
        if (courseRepository.existsByCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Course code already in use: " + code);
        }
        Professor professor = resolveProfessor(req.professorId());
        Course course = new Course(
                code,
                req.title().trim(),
                req.description() != null ? req.description().trim() : null,
                req.credits(),
                req.maxCapacity(),
                req.semester().trim(),
                professor
        );
        Course saved = courseRepository.save(course);
        return CourseResponse.from(saved, 0);
    }

    @Transactional(readOnly = true)
    public CourseResponse findById(Long id) {
        Course course = courseRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Course", id));
        return toResponse(course);
    }

    @Transactional(readOnly = true)
    public Page<CourseResponse> findAll(Pageable pageable, String search, Long professorId, boolean includeDisabled) {
        return courseRepository.findAll(CourseSpecifications.filter(search, professorId, includeDisabled), pageable)
                .map(this::toResponse);
    }

    public CourseResponse update(Long id, CourseRequest req) {
        Course existing = courseRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Course", id));

        String code = req.code().trim().toUpperCase();
        if (!existing.getCode().equalsIgnoreCase(code) && courseRepository.existsByCodeIgnoreCase(code)) {
            throw new DuplicateResourceException("Course code already in use: " + code);
        }

        long enrolled = enrollmentRepository.countByCourseIdAndStatusIn(id, ACTIVE_ENROLLMENT_STATUSES);
        if (req.maxCapacity() < enrolled) {
            throw new BusinessRuleException(
                    "Max capacity (" + req.maxCapacity() + ") cannot be lower than current enrolled students (" + enrolled + ")");
        }

        existing.setCode(code);
        existing.setTitle(req.title().trim());
        existing.setDescription(req.description() != null ? req.description().trim() : null);
        existing.setCredits(req.credits());
        existing.setMaxCapacity(req.maxCapacity());
        existing.setSemester(req.semester().trim());
        existing.setProfessor(resolveProfessor(req.professorId()));

        return toResponse(courseRepository.save(existing));
    }

    public void softDelete(Long id) {
        Course existing = courseRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Course", id));
        existing.setStatus(Status.DISABLE);
        courseRepository.save(existing);
    }

    public CourseResponse restore(Long id) {
        Course existing = courseRepository.findById(id)
                .orElseThrow(() -> ResourceNotFoundException.of("Course", id));
        existing.setStatus(Status.ACTIVE);
        return toResponse(courseRepository.save(existing));
    }

    private Professor resolveProfessor(Long professorId) {
        if (professorId == null) return null;
        Professor professor = professorRepository.findById(professorId)
                .orElseThrow(() -> ResourceNotFoundException.of("Professor", professorId));
        if (professor.getStatus() != Status.ACTIVE) {
            throw new BusinessRuleException("Cannot assign a disabled professor to a course");
        }
        return professor;
    }

    private CourseResponse toResponse(Course course) {
        long enrolled = enrollmentRepository.countByCourseIdAndStatusIn(course.getId(), ACTIVE_ENROLLMENT_STATUSES);
        return CourseResponse.from(course, enrolled);
    }
}
