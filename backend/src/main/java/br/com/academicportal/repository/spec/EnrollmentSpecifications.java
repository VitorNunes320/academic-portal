package br.com.academicportal.repository.spec;

import br.com.academicportal.domain.entity.Enrollment;
import br.com.academicportal.domain.enums.EnrollmentStatus;
import org.springframework.data.jpa.domain.Specification;

public final class EnrollmentSpecifications {

    private EnrollmentSpecifications() {}

    public static Specification<Enrollment> filter(Long courseId, Long studentId, EnrollmentStatus status) {
        Specification<Enrollment> spec = Specification.where(null);
        if (courseId != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("course").get("id"), courseId));
        }
        if (studentId != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("student").get("id"), studentId));
        }
        if (status != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("status"), status));
        }
        return spec;
    }
}
