package br.com.academicportal.controller;

import br.com.academicportal.domain.enums.EnrollmentStatus;
import br.com.academicportal.dto.EnrollmentGradeRequest;
import br.com.academicportal.dto.EnrollmentRequest;
import br.com.academicportal.dto.EnrollmentResponse;
import br.com.academicportal.service.EnrollmentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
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
@Tag(name = "Enrollments", description = "Student course enrollments, grade assignment, and seat capacity enforcement")
public class EnrollmentController {

    private final EnrollmentService service;

    public EnrollmentController(EnrollmentService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(
            summary = "Enroll student in course",
            description = "Enrolls an ACTIVE student in an ACTIVE course while enforcing seat capacity and preventing duplicate active enrollments."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Enrollment created"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "404", description = "Student or course not found"),
            @ApiResponse(responseCode = "409", description = "Student is already enrolled in this course"),
            @ApiResponse(responseCode = "422", description = "Course is full or student/course is disabled")
    })
    public ResponseEntity<EnrollmentResponse> enroll(@Valid @RequestBody EnrollmentRequest req,
                                                     UriComponentsBuilder uriBuilder) {
        EnrollmentResponse created = service.enroll(req);
        URI location = uriBuilder.path("/api/v1/enrollments/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @Operation(
            summary = "List enrollments",
            description = "Returns a paginated list of enrollments filterable by courseId, studentId, and status."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of enrollments returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public Page<EnrollmentResponse> list(
            @ParameterObject Pageable pageable,
            @Parameter(description = "Filter by course ID") @RequestParam(required = false) Long courseId,
            @Parameter(description = "Filter by student ID") @RequestParam(required = false) Long studentId,
            @Parameter(description = "Filter by enrollment status (ENROLLED, COMPLETED, DROPPED)")
            @RequestParam(required = false) EnrollmentStatus status) {
        return service.findAll(courseId, studentId, status, pageable);
    }

    @PatchMapping("/{id}/grade")
    @Operation(
            summary = "Assign grade to enrollment",
            description = "Updates the grade (0.00 to 10.00) and optional status (ENROLLED or COMPLETED). Requires ADMIN or PROFESSOR role."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Grade updated"),
            @ApiResponse(responseCode = "400", description = "Grade outside 0.00-10.00 range"),
            @ApiResponse(responseCode = "403", description = "Requires ADMIN or PROFESSOR role"),
            @ApiResponse(responseCode = "404", description = "Enrollment not found"),
            @ApiResponse(responseCode = "422", description = "Cannot grade a dropped enrollment")
    })
    public EnrollmentResponse updateGrade(@Parameter(description = "Enrollment ID") @PathVariable Long id,
                                          @Valid @RequestBody EnrollmentGradeRequest req) {
        return service.updateGrade(id, req);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Drop enrollment",
            description = "Marks enrollment status as DROPPED and frees the seat in the course. Requires ADMIN or PROFESSOR role."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Enrollment dropped"),
            @ApiResponse(responseCode = "403", description = "Requires ADMIN or PROFESSOR role"),
            @ApiResponse(responseCode = "404", description = "Enrollment not found")
    })
    public ResponseEntity<Void> drop(@Parameter(description = "Enrollment ID") @PathVariable Long id) {
        service.drop(id);
        return ResponseEntity.noContent().build();
    }
}
