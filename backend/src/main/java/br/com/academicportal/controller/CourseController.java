package br.com.academicportal.controller;

import br.com.academicportal.dto.CourseRequest;
import br.com.academicportal.dto.CourseResponse;
import br.com.academicportal.service.CourseService;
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
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/courses")
@Tag(name = "Courses", description = "Course catalog, professor assignment, seat capacity, and occupancy tracking")
public class CourseController {

    private final CourseService service;

    public CourseController(CourseService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(
            summary = "Create course",
            description = "Creates a new course with optional professor assignment. Requires ADMIN or PROFESSOR role."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Course created"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "403", description = "Requires ADMIN or PROFESSOR role"),
            @ApiResponse(responseCode = "409", description = "Course code already exists"),
            @ApiResponse(responseCode = "422", description = "Assigned professor is disabled")
    })
    public ResponseEntity<CourseResponse> create(@Valid @RequestBody CourseRequest req,
                                                 UriComponentsBuilder uriBuilder) {
        CourseResponse created = service.create(req);
        URI location = uriBuilder.path("/api/v1/courses/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @Operation(
            summary = "List courses",
            description = "Returns a paginated list of courses with computed enrolledCount, availableSeats, and occupancyRate."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of courses returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public Page<CourseResponse> list(
            @ParameterObject Pageable pageable,
            @Parameter(description = "Search by code, title, or semester")
            @RequestParam(required = false) String search,
            @Parameter(description = "Filter by assigned professor ID")
            @RequestParam(required = false) Long professorId,
            @Parameter(description = "Include soft-deleted (DISABLE) courses")
            @RequestParam(defaultValue = "false") boolean includeDisabled) {
        return service.findAll(pageable, search, professorId, includeDisabled);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get course by ID", description = "Returns course details along with real-time seat occupancy metrics.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Course found"),
            @ApiResponse(responseCode = "404", description = "Course not found")
    })
    public CourseResponse findById(@Parameter(description = "Course ID") @PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update course",
            description = "Updates course metadata and capacity (cannot reduce capacity below active enrollments). Requires ADMIN or PROFESSOR role."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Course updated"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "403", description = "Requires ADMIN or PROFESSOR role"),
            @ApiResponse(responseCode = "404", description = "Course or professor not found"),
            @ApiResponse(responseCode = "409", description = "Course code already exists"),
            @ApiResponse(responseCode = "422", description = "Capacity lower than active enrollments or disabled professor")
    })
    public CourseResponse update(@Parameter(description = "Course ID") @PathVariable Long id,
                                 @Valid @RequestBody CourseRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "Soft-delete course", description = "Marks course status as DISABLE. Requires ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Course disabled"),
            @ApiResponse(responseCode = "403", description = "Requires ADMIN role"),
            @ApiResponse(responseCode = "404", description = "Course not found")
    })
    public ResponseEntity<Void> delete(@Parameter(description = "Course ID") @PathVariable Long id) {
        service.softDelete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    @Operation(summary = "Restore disabled course", description = "Restores a disabled course back to ACTIVE status. Requires ADMIN role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Course restored"),
            @ApiResponse(responseCode = "403", description = "Requires ADMIN role"),
            @ApiResponse(responseCode = "404", description = "Course not found")
    })
    public CourseResponse restore(@Parameter(description = "Course ID") @PathVariable Long id) {
        return service.restore(id);
    }
}
