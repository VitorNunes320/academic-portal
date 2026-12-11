package br.com.academicportal.repository.spec;

import br.com.academicportal.domain.entity.Student;
import br.com.academicportal.domain.enums.Status;
import org.springframework.data.jpa.domain.Specification;

public final class StudentSpecifications {

    private StudentSpecifications() {}

    public static Specification<Student> filter(String search, boolean includeDisabled) {
        Specification<Student> spec = Specification.where(null);
        if (!includeDisabled) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("status"), Status.ACTIVE));
        }
        if (search != null && !search.isBlank()) {
            String pattern = "%" + search.trim().toLowerCase() + "%";
            spec = spec.and((root, q, cb) -> cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("emailAddress")), pattern),
                    cb.like(cb.lower(root.get("studentNumber")), pattern)
            ));
        }
        return spec;
    }
}
