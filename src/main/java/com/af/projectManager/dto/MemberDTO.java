package com.af.projectManager.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;

@Schema(description = "Membro retornado pela API externa de membros (simulada internamente em /external/api/members). ")
public record MemberDTO(
        Long id,
        @NotBlank String nome,
        @NotBlank String atribuicao
    ) {
}
