package com.af.projectManager.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Dados para criar um novo membro na API externa simulada (POST /external/api/members).")
public record MemberCreateRequestDTO(
        @NotBlank String nome,
        @NotBlank String atribuicao
    ) {
}
