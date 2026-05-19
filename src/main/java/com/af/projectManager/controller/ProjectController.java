package com.af.projectManager.controller;

import com.af.projectManager.dto.MemberAssignmentDTO;
import com.af.projectManager.dto.ProjectFilterDTO;
import com.af.projectManager.dto.ProjectRequestDTO;
import com.af.projectManager.dto.ProjectResponseDTO;
import com.af.projectManager.dto.StatusChangeDTO;
import com.af.projectManager.service.ProjectService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import java.net.URI;
import org.springdoc.core.annotations.ParameterObject;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/projects")
@Tag(name = "Projects")
public class ProjectController {

    private final ProjectService projectService;

    public ProjectController(ProjectService projectService) {
        this.projectService = projectService;
    }

    @Operation(summary = "Criar projeto")
    @PostMapping
    public ResponseEntity<ProjectResponseDTO> create(@RequestBody @Valid ProjectRequestDTO request) {
        ProjectResponseDTO created = projectService.create(request);
        return ResponseEntity.created(URI.create("/api/projects/" + created.id())).body(created);
    }

    @Operation(summary = "Atualizar projeto")
    @PutMapping("/{id}")
    public ProjectResponseDTO update(@PathVariable Long id, @RequestBody @Valid ProjectRequestDTO request) {
        return projectService.update(id, request);
    }

    @Operation(summary = "Busca projeto por id")
    @GetMapping("/{id}")
    public ProjectResponseDTO findById(@PathVariable Long id) {
        return projectService.findById(id);
    }

    @Operation(summary = "Lista projetos por pagina e filtro")
    @GetMapping
    public Page<ProjectResponseDTO> list(@ParameterObject ProjectFilterDTO filter, @ParameterObject Pageable pageable) {
        return projectService.list(filter, pageable);
    }

    @Operation(summary = "Remover projeto")
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        projectService.delete(id);
        return ResponseEntity.noContent().build();
    }

    @Operation(summary = "Mudar status do projeto")
    @PutMapping("/{id}/status")
    public ProjectResponseDTO changeStatus(@PathVariable Long id, @RequestBody @Valid StatusChangeDTO body) {
        return projectService.changeStatus(id, body.status());
    }

    @Operation(summary = "Associar membros")
    @PostMapping("/{id}/assign-members")
    public ProjectResponseDTO assignMembers(@PathVariable Long id, @RequestBody @Valid MemberAssignmentDTO body) {
        return projectService.assignMembers(id, body.memberIds());
    }

    @Operation(summary = "Remover membro")
    @DeleteMapping("/{id}/remove-member/{memberId}")
    public ProjectResponseDTO removeMember(@PathVariable Long id, @PathVariable Long memberId) {
        return projectService.removeMember(id, memberId);
    }
}
