package br.com.academicportal.controller;

import br.com.academicportal.dto.StudentRequest;
import br.com.academicportal.dto.StudentResponse;
import br.com.academicportal.service.StudentService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RequestPart;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;

@RestController
@RequestMapping("/api/v1/students")
@Tag(name = "Students", description = "Student registration, search, soft delete, restore, and profile photo management")
public class StudentController {

    private final StudentService service;

    public StudentController(StudentService service) {
        this.service = service;
    }

    @PostMapping
    @Operation(
            summary = "Create student",
            description = "Creates a new student with optional nested addresses. Requires ADMIN or PROFESSOR role."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Student created"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "403", description = "Requires ADMIN or PROFESSOR role"),
            @ApiResponse(responseCode = "409", description = "Email or student number already in use")
    })
    public ResponseEntity<StudentResponse> create(@Valid @RequestBody StudentRequest req,
                                                  UriComponentsBuilder uriBuilder) {
        StudentResponse created = service.create(req);
        URI location = uriBuilder.path("/api/v1/students/{id}").buildAndExpand(created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @GetMapping
    @Operation(
            summary = "List students",
            description = "Returns a paginated list of students with optional search by name, email, or student number."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Page of students returned"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public Page<StudentResponse> list(
            @ParameterObject Pageable pageable,
            @Parameter(description = "Include soft-deleted (DISABLE) students")
            @RequestParam(defaultValue = "false") boolean includeDisabled,
            @Parameter(description = "Case-insensitive search across name, email, and student number")
            @RequestParam(required = false) String search) {
        return service.findAll(pageable, includeDisabled, search);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get student by ID", description = "Returns full student details including addresses and audit timestamps.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student found"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public StudentResponse findById(@Parameter(description = "Student ID") @PathVariable Long id) {
        return service.findById(id);
    }

    @PutMapping("/{id}")
    @Operation(
            summary = "Update student",
            description = "Updates student data and replaces the address list. Requires ADMIN or PROFESSOR role."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student updated"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "403", description = "Requires ADMIN or PROFESSOR role"),
            @ApiResponse(responseCode = "404", description = "Student not found"),
            @ApiResponse(responseCode = "409", description = "Email or student number already in use")
    })
    public StudentResponse update(@Parameter(description = "Student ID") @PathVariable Long id,
                                  @Valid @RequestBody StudentRequest req) {
        return service.update(id, req);
    }

    @DeleteMapping("/{id}")
    @Operation(
            summary = "Soft-delete student",
            description = "Marks student status as DISABLE without removing data. Requires ADMIN role."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Student disabled"),
            @ApiResponse(responseCode = "403", description = "Requires ADMIN role"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public ResponseEntity<Void> delete(@Parameter(description = "Student ID") @PathVariable Long id) {
        service.softDelete(id);
        return ResponseEntity.noContent().build();
    }

    @PostMapping("/{id}/restore")
    @Operation(
            summary = "Restore disabled student",
            description = "Restores a disabled student back to ACTIVE status. Requires ADMIN role."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Student restored"),
            @ApiResponse(responseCode = "403", description = "Requires ADMIN role"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public StudentResponse restore(@Parameter(description = "Student ID") @PathVariable Long id) {
        return service.restore(id);
    }

    @PostMapping(value = "/{id}/photo", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(
            summary = "Upload student photo",
            description = "Uploads JPEG, PNG, WEBP, or GIF up to 5 MB and replaces any previous photo. Requires ADMIN or PROFESSOR role."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Photo uploaded and linked to student"),
            @ApiResponse(responseCode = "400", description = "Unsupported file type or empty file"),
            @ApiResponse(responseCode = "403", description = "Requires ADMIN or PROFESSOR role"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public StudentResponse uploadPhoto(@Parameter(description = "Student ID") @PathVariable Long id,
                                       @RequestPart("file") MultipartFile file) {
        return service.uploadPhoto(id, file);
    }

    @DeleteMapping("/{id}/photo")
    @Operation(
            summary = "Delete student photo",
            description = "Removes the student's stored photo file and clears the photo field. Requires ADMIN or PROFESSOR role."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Photo removed"),
            @ApiResponse(responseCode = "403", description = "Requires ADMIN or PROFESSOR role"),
            @ApiResponse(responseCode = "404", description = "Student not found")
    })
    public StudentResponse deletePhoto(@Parameter(description = "Student ID") @PathVariable Long id) {
        return service.deletePhoto(id);
    }
}
