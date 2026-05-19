package com.af.projectManager.service;

import com.af.projectManager.domain.Member;
import com.af.projectManager.domain.MemberRole;
import com.af.projectManager.domain.Project;
import com.af.projectManager.domain.ProjectStatus;
import com.af.projectManager.dto.ProjectFilterDTO;
import com.af.projectManager.dto.ProjectRequestDTO;
import com.af.projectManager.dto.ProjectResponseDTO;
import com.af.projectManager.exception.BusinessException;
import com.af.projectManager.exception.ResourceNotFoundException;
import com.af.projectManager.mapper.ProjectMapper;
import com.af.projectManager.repository.ProjectRepository;
import com.af.projectManager.repository.ProjectSpecifications;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ProjectService {

    static final int MIN_MEMBERS = 1;
    static final int MAX_MEMBERS = 10; //reduzido para 3 para fins de teste
    static final int MAX_ACTIVE_PROJECTS_PER_MEMBER = 3;

    private final ProjectRepository projectRepository;
    private final MemberService memberService;
    private final RiskClassificationService riskClassificationService;
    private final StatusTransitionValidator statusTransitionValidator;

    public ProjectService(ProjectRepository projectRepository,
                          MemberService memberService,
                          RiskClassificationService riskClassificationService,
                          StatusTransitionValidator statusTransitionValidator) {
        this.projectRepository = projectRepository;
        this.memberService = memberService;
        this.riskClassificationService = riskClassificationService;
        this.statusTransitionValidator = statusTransitionValidator;
    }

    @Transactional
    public ProjectResponseDTO create(ProjectRequestDTO request) {
        Project project = new Project();
        project.setStatus(ProjectStatus.EM_ANALISE);
        applyRequest(project, request);
        return toResponse(projectRepository.save(project));
    }

    @Transactional
    public ProjectResponseDTO update(Long id, ProjectRequestDTO request) {
        return toResponse(applyRequest(findEntity(id), request));
    }

    private Project applyRequest(Project project, ProjectRequestDTO request) {
        validateDates(request);
        project.setName(request.name());
        project.setStartDate(request.startDate());
        project.setExpectedEndDate(request.expectedEndDate());
        project.setActualEndDate(request.actualEndDate());
        project.setTotalBudget(request.totalBudget());
        project.setDescription(request.description());
        Member resolvedManager = memberService.resolve(request.managerId());
        if (resolvedManager.getRole() != MemberRole.GERENTE) {
            throw new BusinessException("Membro " + resolvedManager.getId() + " não é gerente");
        }
        validateActiveProjectsCapacity(resolvedManager.getId(), project.getId(), project.getStatus());
        project.setManager(resolvedManager);
        return project;
    }

    private void validateActiveProjectsCapacity(Long memberId, Long excludeProjectId, ProjectStatus currentStatus) {
        if (currentStatus != null && currentStatus.isTerminal()) {
            return;
        }
        long active = projectRepository.countActiveProjectsForMember(memberId, excludeProjectId);
        if (active >= MAX_ACTIVE_PROJECTS_PER_MEMBER) {
            throw new BusinessException("Membro " + memberId
                    + " já está alocado em " + MAX_ACTIVE_PROJECTS_PER_MEMBER + " projetos ativos");
        }
    }

    @Transactional(readOnly = true)
    public ProjectResponseDTO findById(Long id) {
        return toResponse(findEntity(id));
    }

    @Transactional(readOnly = true)
    public Page<ProjectResponseDTO> list(ProjectFilterDTO filter, Pageable pageable) {
        return projectRepository.findAll(ProjectSpecifications.from(filter), pageable)
                .map(this::toResponse);
    }

    @Transactional
    public void delete(Long id) {
        Project project = findEntity(id);
        if (project.getStatus().blocksDeletion()) {
            throw new BusinessException("Projeto não pode ser excluído no status atual: " + project.getStatus());
        }
        projectRepository.delete(project);
    }

    @Transactional
    public ProjectResponseDTO changeStatus(Long id, ProjectStatus newStatus) {
        Project project = findEntity(id);
        statusTransitionValidator.validate(project.getStatus(), newStatus);
        project.setStatus(newStatus);
        return toResponse(project);
    }

    @Transactional
    public ProjectResponseDTO assignMembers(Long projectId, List<Long> memberIds) {
        Project project = findEntity(projectId);
        Set<Member> resolved = new HashSet<>();
        for (Long memberId : memberIds) {
            Member member = memberService.resolve(memberId);
            if (member.getRole() != MemberRole.FUNCIONARIO) {
                throw new BusinessException("Apenas membros com atribuição 'funcionário' podem ser alocados.");
            }
            long active = projectRepository.countActiveProjectsForMember(member.getId(), project.getId());
            boolean alreadyInThisProject = project.getMembers().stream().anyMatch(m -> m.getId().equals(member.getId()));
            long futureCount = alreadyInThisProject ? active : active + 1;
            if (!project.getStatus().isTerminal() && futureCount > MAX_ACTIVE_PROJECTS_PER_MEMBER) {
                throw new BusinessException("Membro " + member.getId()
                        + " já está alocado em " + MAX_ACTIVE_PROJECTS_PER_MEMBER + " projetos ativos");
            }
            resolved.add(member);
        }
        Set<Member> updated = new HashSet<>(project.getMembers());
        updated.addAll(resolved);
        validateMemberCount(updated.size());
        project.setMembers(updated);
        return toResponse(project);
    }

    @Transactional
    public ProjectResponseDTO removeMember(Long projectId, Long memberId) {
        Project project = findEntity(projectId);
        boolean removed = project.getMembers().removeIf(m -> m.getId().equals(memberId));
        if (!removed) {
            throw new ResourceNotFoundException("Membro " + memberId + " não está alocado ao projeto " + projectId);
        }
        return toResponse(project);
    }

    private void validateMemberCount(int count) {
        if (count < MIN_MEMBERS) {
            throw new BusinessException("O projeto precisa ter pelo menos " + MIN_MEMBERS + " membro alocado");
        }
        if (count > MAX_MEMBERS) {
            throw new BusinessException("O projeto não pode ter mais que " + MAX_MEMBERS + " membros alocados");
        }
    }

    private Project findEntity(Long id) {
        return projectRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projeto não encontrado: " + id));
    }

    private void validateDates(ProjectRequestDTO request) {
        if (request.expectedEndDate().isBefore(request.startDate())) {
            throw new BusinessException("Previsão de término não pode ser anterior à data de início");
        }
        if (request.actualEndDate() != null && request.actualEndDate().isBefore(request.startDate())) {
            throw new BusinessException("Data real de término não pode ser anterior à data de início");
        }
    }

    private ProjectResponseDTO toResponse(Project project) {
        return ProjectMapper.toResponseDTO(project, riskClassificationService.classify(project));
    }
}
