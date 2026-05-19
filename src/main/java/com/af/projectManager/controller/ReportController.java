package com.af.projectManager.controller;

import com.af.projectManager.dto.PortfolioReportDTO;
import com.af.projectManager.service.ReportService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/reports")
@Tag(name = "Reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @Operation(summary = "Aggregated portfolio summary")
    @GetMapping("/portfolio")
    public PortfolioReportDTO portfolio() {
        return reportService.generate();
    }
}
