package br.com.academicportal.dto;

import br.com.academicportal.domain.enums.EnrollmentStatus;
import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;

import java.math.BigDecimal;

public record EnrollmentGradeRequest(
        @NotNull @DecimalMin("0.00") @DecimalMax("10.00") BigDecimal grade,
        EnrollmentStatus status
) {}
