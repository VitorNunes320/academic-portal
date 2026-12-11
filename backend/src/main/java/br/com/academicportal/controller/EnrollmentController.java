package br.com.academicportal.controller;

import br.com.academicportal.domain.enums.EnrollmentStatus;
import br.com.academicportal.dto.EnrollmentGradeRequest;
import br.com.academicportal.dto.EnrollmentRequest;
import br.com.academicportal.dto.EnrollmentResponse;
import br.com.academicportal.service.EnrollmentService;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/enrollments")
@Tag(name = "Enrollments", description = "Student course enrollments, grades, and capacity enforcement")
public class EnrollmentController {

    private final EnrollmentService service;

    public EnrollmentController(EnrollmentService service) {
        this.service = service;
    }

    @PostMapping
    public ResponseEntity<EnrollmentResponse> enroll(@Valid @RequestBody EnrollmentRequest req,
                                                     UriComponentsBuilder uriBuilder) {
        EnrollmentResponse created = service.enroll(req);
        URI location = uriBuilder.path("/api/v1/enrollments/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    public Page<EnrollmentResponse> list(Pageable pageable,
                                         @RequestParam(required = false) Long courseId,
                                         @RequestParam(required = false) Long studentId,
                                         @RequestParam(required = false) EnrollmentStatus status) {
        return service.findAll(courseId, studentId, status, pageable);
    }

    @PatchMapping("/{id}/grade")
    public EnrollmentResponse updateGrade(@PathVariable Long id,
                                          @Valid @RequestBody EnrollmentGradeRequest req) {
        return service.updateGrade(id, req);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> drop(@PathVariable Long id) {
        service.drop(id);
        return ResponseEntity.noContent().build();
    }
}
