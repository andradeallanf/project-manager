package com.af.projectManager.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotEmpty;
import java.util.List;

@Schema(description = "Lista de id de membros a serem alocados a um projeto")
public record MemberAssignmentDTO(
        @NotEmpty List<Long> memberIds
    ) {
}
