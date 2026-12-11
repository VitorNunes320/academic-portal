package br.com.academicportal.controller;

import br.com.academicportal.dto.DashboardSummaryResponse;
import br.com.academicportal.service.DashboardService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/v1/dashboard")
@Tag(name = "Dashboard", description = "Aggregated academic KPIs and course occupancy overview")
public class DashboardController {

    private final DashboardService service;

    public DashboardController(DashboardService service) {
        this.service = service;
    }

    @GetMapping("/summary")
    @Operation(
            summary = "Get academic KPI summary",
            description = "Returns counts of active students, professors, courses, enrollments, average occupancy rate, average grade, and top courses by occupancy."
    )
    @ApiResponses({
            @ApiResponse(responseCode = "200", description = "Summary calculated"),
            @ApiResponse(responseCode = "401", description = "Authentication required")
    })
    public DashboardSummaryResponse summary() {
        return service.getSummary();
    }
}
