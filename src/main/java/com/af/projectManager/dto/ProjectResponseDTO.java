package com.af.projectManager.dto;

import com.af.projectManager.domain.ProjectStatus;
import com.af.projectManager.domain.RiskLevel;
import io.swagger.v3.oas.annotations.media.Schema;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Schema(description = "Dados do projeto retornado pelos endpoints de leitura")
public record ProjectResponseDTO(
        Long id,
        String name,
        LocalDate startDate,
        LocalDate expectedEndDate,
        LocalDate actualEndDate,
        BigDecimal totalBudget,
        String description,
        MemberDTO manager,
        ProjectStatus status,
        RiskLevel riskLevel,
        List<MemberDTO> members
    ) {
}
