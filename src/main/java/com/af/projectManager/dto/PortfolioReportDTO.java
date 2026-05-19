package com.af.projectManager.dto;

import com.af.projectManager.domain.ProjectStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.util.Map;

@Schema(description = "Dados do portfolio de projetos para relatorio")
public record PortfolioReportDTO(
        Map<ProjectStatus, Long> countByStatus,
        Map<ProjectStatus, BigDecimal> budgetByStatus,
        Double averageDurationDaysOfClosedProjects,
        long uniqueMembersAllocated
    ) {
}
