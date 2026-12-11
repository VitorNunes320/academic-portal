package br.com.academicportal.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

public record CourseRequest(
        @NotBlank @Size(max = 30) String code,
        @NotBlank @Size(max = 160) String title,
        @Size(max = 500) String description,
        @NotNull @Min(1) @Max(20) Integer credits,
        @NotNull @Min(1) @Max(500) Integer maxCapacity,
        @NotBlank @Size(max = 20) String semester,
        Long professorId
) {}
