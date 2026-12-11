package br.com.academicportal.controller;

import br.com.academicportal.dto.ProfessorRequest;
import br.com.academicportal.dto.ProfessorResponse;
import br.com.academicportal.service.ProfessorService;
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
@RequestMapping("/api/v1/professors")
@Tag(name = "Professors", description = "Faculty management with ADMIN-restricted write operations")
public class ProfessorController {

    private final ProfessorService service;

    public ProfessorController(ProfessorService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(
            summary = "Create professor",
            description = "Creates a new professor record with optional addresses. Requires ADMIN role."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Professor created"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "403", description = "Requires ADMIN role"),
            @ApiResponse(responseCode = "409", description = "Email already in use")
    })
    public ResponseEntity<ProfessorResponse> create(@Valid @RequestBody ProfessorRequest req,
                                                    UriComponentsBuilder uriBuilder) {
        ProfessorResponse created = service.create(req);
        URI location = uriBuilder.path("/api/v1/professors/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @Operation(
            summary = "List professors",
            description = "Returns a paginated list of professors with optional search by name or email."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of professors returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public Page<ProfessorResponse> list(
            @ParameterObject Pageable pageable,
            @Parameter(description = "Include soft-deleted (DISABLE) professors")
            @RequestParam(defaultValue = "false") boolean includeDisabled,
            @Parameter(description = "Case-insensitive search across name and email")
            @RequestParam(required = false) String search) {
        return service.findAll(pageable, includeDisabled, search);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get professor by ID", description = "Returns full professor details including salary, addresses, and audit timestamps.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Professor found"),
            @ApiResponse(responseCode = "404", description = "Professor not found")
    })
    public ProfessorResponse findById(@Parameter(description = "Professor ID") @PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update professor",
            description = "Updates professor data and replaces the address list. Requires ADMIN role."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Professor updated"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "403", description = "Requires ADMIN role"),
            @ApiResponse(responseCode = "404", description = "Professor not found"),
            @ApiResponse(responseCode = "409", description = "Email already in use")
    })
    public ProfessorResponse update(@Parameter(description = "Professor ID") @PathVariable Long id,
                                    @Valid @RequestBody ProfessorRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Soft-delete professor",
            description = "Marks professor status as DISABLE. Requires ADMIN role."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Professor disabled"),
            @ApiResponse(responseCode = "403", description = "Requires ADMIN role"),
            @ApiResponse(responseCode = "404", description = "Professor not found")
    })
    public ResponseEntity<Void> delete(@Parameter(description = "Professor ID") @PathVariable Long id) {
        service.softDelete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    @Operation(
            summary = "Restore disabled professor",
            description = "Restores a disabled professor back to ACTIVE status. Requires ADMIN role."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Professor restored"),
            @ApiResponse(responseCode = "403", description = "Requires ADMIN role"),
            @ApiResponse(responseCode = "404", description = "Professor not found")
    })
    public ProfessorResponse restore(@Parameter(description = "Professor ID") @PathVariable Long id) {
        return service.restore(id);
    }
}
