package com.af.projectManager.dto;

import com.af.projectManager.domain.ProjectStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Filtros opcionais para a listagem paginada de projetos (GET /api/projects).")
public record ProjectFilterDTO(
        String name,
        ProjectStatus status,
        Long managerId,
        LocalDate startDateFrom,
        LocalDate startDateTo,
        BigDecimal minBudget,
        BigDecimal maxBudget
    ) {
}
