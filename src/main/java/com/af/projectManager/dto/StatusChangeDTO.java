package com.af.projectManager.dto;

import com.af.projectManager.domain.ProjectStatus;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotNull;

@Schema(description = "Status do projeto")
public record StatusChangeDTO(
        @NotNull ProjectStatus status
    ) {
}
