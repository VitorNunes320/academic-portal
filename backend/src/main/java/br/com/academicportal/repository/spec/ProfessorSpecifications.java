package br.com.academicportal.repository.spec;

import br.com.academicportal.domain.entity.Professor;
import br.com.academicportal.domain.enums.Status;
import org.springframework.data.jpa.domain.Specification;

public final class ProfessorSpecifications {

    private ProfessorSpecifications() {}

    public static Specification<Professor> filter(String search, boolean includeDisabled) {
        Specification<Professor> spec = Specification.where(null);
        if (!includeDisabled) {
            spec = spec.and((root, q, cb) -> cb.equal(root.get("status"), Status.ACTIVE));
        }
        if (search != null && !search.isBlank()) {
            String pattern = "%" + search.trim().toLowerCase() + "%";
            spec = spec.and((root, q, cb) -> cb.or(
                    cb.like(cb.lower(root.get("name")), pattern),
                    cb.like(cb.lower(root.get("emailAddress")), pattern)
            ));
        }
        return spec;
    }
}
