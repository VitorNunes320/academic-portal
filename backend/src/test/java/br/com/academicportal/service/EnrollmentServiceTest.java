package br.com.academicportal.service;

import br.com.academicportal.domain.entity.Course;
import br.com.academicportal.domain.entity.Enrollment;
import br.com.academicportal.domain.entity.Student;
import br.com.academicportal.domain.enums.EnrollmentStatus;
import br.com.academicportal.domain.enums.Status;
import br.com.academicportal.dto.EnrollmentRequest;
import br.com.academicportal.exception.BusinessRuleException;
import br.com.academicportal.exception.DuplicateResourceException;
import br.com.academicportal.repository.CourseRepository;
import br.com.academicportal.repository.EnrollmentRepository;
import br.com.academicportal.repository.StudentRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class EnrollmentServiceTest {

    @Mock
    EnrollmentRepository enrollmentRepository;
    @Mock
    StudentRepository studentRepository;
    @Mock
    CourseRepository courseRepository;

    @InjectMocks
    EnrollmentService service;

    @Test
    void enroll_disabledStudent_throwsBusinessRuleException() {
        Student student = new Student("Ana", "11999999999", "ana@test.com", "S1", null);
        student.setId(1L);
        student.setStatus(Status.DISABLE);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));

        assertThatThrownBy(() -> service.enroll(new EnrollmentRequest(1L, 10L)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("Disabled student");
    }

    @Test
    void enroll_courseAtCapacity_throwsBusinessRuleException() {
        Student student = new Student("Ana", "11999999999", "ana@test.com", "S1", null);
        student.setId(1L);
        Course course = new Course("CS-101", "Algorithms", null, 4, 2, "2026.2", null);
        course.setId(10L);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(10L)).thenReturn(Optional.of(course));
        when(enrollmentRepository.findByStudentIdAndCourseId(1L, 10L)).thenReturn(Optional.empty());
        when(enrollmentRepository.countByCourseIdAndStatusIn(eq(10L), anyList())).thenReturn(2L);

        assertThatThrownBy(() -> service.enroll(new EnrollmentRequest(1L, 10L)))
                .isInstanceOf(BusinessRuleException.class)
                .hasMessageContaining("maximum capacity");
    }

    @Test
    void enroll_duplicateActiveEnrollment_throwsDuplicateResourceException() {
        Student student = new Student("Ana", "11999999999", "ana@test.com", "S1", null);
        student.setId(1L);
        Course course = new Course("CS-101", "Algorithms", null, 4, 20, "2026.2", null);
        course.setId(10L);
        Enrollment existing = new Enrollment(student, course);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(10L)).thenReturn(Optional.of(course));
        when(enrollmentRepository.findByStudentIdAndCourseId(1L, 10L)).thenReturn(Optional.of(existing));

        assertThatThrownBy(() -> service.enroll(new EnrollmentRequest(1L, 10L)))
                .isInstanceOf(DuplicateResourceException.class);
    }

    @Test
    void enroll_validRequest_returnsEnrolledResponse() {
        Student student = new Student("Ana", "11999999999", "ana@test.com", "S1", null);
        student.setId(1L);
        Course course = new Course("CS-101", "Algorithms", null, 4, 20, "2026.2", null);
        course.setId(10L);

        when(studentRepository.findById(1L)).thenReturn(Optional.of(student));
        when(courseRepository.findById(10L)).thenReturn(Optional.of(course));
        when(enrollmentRepository.findByStudentIdAndCourseId(1L, 10L)).thenReturn(Optional.empty());
        when(enrollmentRepository.countByCourseIdAndStatusIn(eq(10L), anyList())).thenReturn(5L);
        when(enrollmentRepository.save(any(Enrollment.class))).thenAnswer(inv -> {
            Enrollment e = inv.getArgument(0);
            e.setId(99L);
            return e;
        });

        var res = service.enroll(new EnrollmentRequest(1L, 10L));
        assertThat(res.id()).isEqualTo(99L);
        assertThat(res.status()).isEqualTo(EnrollmentStatus.ENROLLED);
    }
}
