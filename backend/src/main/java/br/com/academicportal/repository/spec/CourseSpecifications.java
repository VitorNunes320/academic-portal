package br.com.academicportal.repository.spec;

import br.com.academicportal.domain.entity.Course;
import br.com.academicportal.domain.enums.Status;
import org.springframework.data.jpa.domain.Specification;

public final class CourseSpecifications {

    private CourseSpecifications() {}

    public static Specification<Course> filter(String search, Long professorId, boolean includeDisabled) {
        Specification<Course> spec = Specification.where(null);
        if (!includeDisabled) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("status"), Status.ACTIVE));
        }
        if (professorId != null) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("professor").get("id"), professorId));
        }
        if (search != null && !search.isBlank()) {
            String pattern = "%" + search.trim().toLowerCase() + "%";
            spec = spec.and((root, q, cb) -> cb.or(
                    cb.like(cb.lower(root.get("code")), pattern),
                    cb.like(cb.lower(root.get("title")), pattern),
                    cb.like(cb.lower(root.get("semester")), pattern)
            ));
        }
        return spec;
    }
}
