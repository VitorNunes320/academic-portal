package br.com.academicportal.controller;

import br.com.academicportal.dto.AddressRequest;
import br.com.academicportal.dto.AddressResponse;
import br.com.academicportal.service.AddressService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.util.UriComponentsBuilder;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/v1/persons/{personId}/addresses")
@Tag(name = "Addresses", description = "Address management linked to any person (Student or Professor)")
public class AddressController {

    private final AddressService service;

    public AddressController(AddressService service) {
        this.service = service;
    }

    @GetMapping
    @Operation(summary = "List addresses for a person", description = "Returns all addresses associated with the given student or professor ID.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Addresses returned"),
            @ApiResponse(responseCode = "404", description = "Person not found")
    })
    public List<AddressResponse> list(@Parameter(description = "Person ID (Student or Professor)") @PathVariable Long personId) {
        return service.findAllByPerson(personId);
    }

    @PostMapping
    @Operation(summary = "Add address to a person", description = "Attaches a new address to the specified person. Requires ADMIN or PROFESSOR role.")
    @ApiResponses({
            @ApiResponse(responseCode = "201", description = "Address created"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "403", description = "Requires ADMIN or PROFESSOR role"),
            @ApiResponse(responseCode = "404", description = "Person not found")
    })
    public ResponseEntity<AddressResponse> create(
            @Parameter(description = "Person ID") @PathVariable Long personId,
            @Valid @RequestBody AddressRequest req,
            UriComponentsBuilder uriBuilder) {
        AddressResponse created = service.create(personId, req);
        URI location = uriBuilder.path("/api/v1/persons/{personId}/addresses/{id}")
                .buildAndExpand(personId, created.id()).toUri();
        return ResponseEntity.created(location).body(created);
    }

    @PutMapping("/{addressId}")
    @Operation(summary = "Update address", description = "Updates an existing address belonging to the specified person. Requires ADMIN or PROFESSOR role.")
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Address updated"),
            @ApiResponse(responseCode = "400", description = "Validation error"),
            @ApiResponse(responseCode = "403", description = "Requires ADMIN or PROFESSOR role"),
            @ApiResponse(responseCode = "404", description = "Address not found for person")
    })
    public AddressResponse update(
            @Parameter(description = "Person ID") @PathVariable Long personId,
            @Parameter(description = "Address ID") @PathVariable Long addressId,
            @Valid @RequestBody AddressRequest req) {
        return service.update(personId, addressId, req);
    }

    @DeleteMapping("/{addressId}")
    @Operation(summary = "Delete address", description = "Removes an address from the specified person. Requires ADMIN or PROFESSOR role.")
    @ApiResponses({
            @ApiResponse(responseCode = "204", description = "Address removed"),
            @ApiResponse(responseCode = "403", description = "Requires ADMIN or PROFESSOR role"),
            @ApiResponse(responseCode = "404", description = "Address not found for person")
    })
    public ResponseEntity<Void> delete(
            @Parameter(description = "Person ID") @PathVariable Long personId,
            @Parameter(description = "Address ID") @PathVariable Long addressId) {
        service.delete(personId, addressId);
        return ResponseEntity.noContent().build();
    }
}
