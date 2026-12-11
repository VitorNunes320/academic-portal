package br.com.academicportal.repository;

import br.com.academicportal.domain.entity.Professor;
import br.com.academicportal.domain.enums.Status;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProfessorRepository extends JpaRepository<Professor, Long>, JpaSpecificationExecutor<Professor> {

    Page<Professor> findAllByStatus(Status status, Pageable pageable);

    Optional<Professor> findByEmailAddress(String emailAddress);

    boolean existsByEmailAddress(String emailAddress);

    long countByStatus(Status status);
}
