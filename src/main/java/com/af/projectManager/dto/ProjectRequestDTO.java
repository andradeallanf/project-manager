package com.af.projectManager.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

@Schema(description = "Dados de entrada para criar ou atualizar um projeto")
public record ProjectRequestDTO(
        @NotBlank @Size(max = 150) String name,
        @NotNull LocalDate startDate,
        @NotNull LocalDate expectedEndDate,
        LocalDate actualEndDate,
        @NotNull @DecimalMin(value = "0.00", inclusive = true) BigDecimal totalBudget,
        @Size(max = 2000) String description,
        @NotNull Long managerId
    ) {
}
