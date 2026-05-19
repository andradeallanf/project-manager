package com.af.projectManager.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;

import com.af.projectManager.domain.Member;
import com.af.projectManager.domain.MemberRole;
import com.af.projectManager.domain.Project;
import com.af.projectManager.domain.ProjectStatus;
import com.af.projectManager.dto.ProjectRequestDTO;
import com.af.projectManager.exception.BusinessException;
import com.af.projectManager.exception.InvalidStatusTransitionException;
import com.af.projectManager.exception.ResourceNotFoundException;
import com.af.projectManager.repository.ProjectRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.HashSet;
import java.util.List;
import java.util.Optional;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ProjectServiceTest {

    @Mock ProjectRepository projectRepository;
    @Mock MemberService memberService;
    @Mock RiskClassificationService riskClassificationService;
    @Mock StatusTransitionValidator statusTransitionValidator;

    @InjectMocks ProjectService projectService;

    private Member manager;
    private Member employee;

    @BeforeEach
    void setUp() {
        manager = member(1L, MemberRole.GERENTE);
        employee = member(2L, MemberRole.FUNCIONARIO);
    }

    @Test
    void createShouldRejectExpectedEndBeforeStartDate() {
        ProjectRequestDTO req = request(LocalDate.of(2025, 5, 1), LocalDate.of(2025, 4, 1), null);
        assertThatThrownBy(() -> projectService.create(req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Previsão de término");
    }

    @Test
    void createShouldRejectActualEndBeforeStartDate() {
        ProjectRequestDTO req = request(LocalDate.of(2025, 5, 1), LocalDate.of(2025, 6, 1), LocalDate.of(2025, 4, 30));
        assertThatThrownBy(() -> projectService.create(req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("Data real");
    }

    @Test
    void createShouldPersistProjectInEmAnaliseStatus() {
        ProjectRequestDTO req = request(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 4, 1), null);
        when(memberService.resolve(1L)).thenReturn(manager);
        when(projectRepository.save(any(Project.class))).thenAnswer(inv -> inv.getArgument(0));
        projectService.create(req);
        org.mockito.ArgumentCaptor<Project> captor = org.mockito.ArgumentCaptor.forClass(Project.class);
        org.mockito.Mockito.verify(projectRepository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(ProjectStatus.EM_ANALISE);
        assertThat(captor.getValue().getManager()).isSameAs(manager);
    }

    @Test
    void deleteShouldRejectWhenStatusBlocksDeletion() {
        Project p = projectInStatus(ProjectStatus.EM_ANDAMENTO);
        when(projectRepository.findById(10L)).thenReturn(Optional.of(p));
        assertThatThrownBy(() -> projectService.delete(10L))
                .isInstanceOf(BusinessException.class);
        org.mockito.Mockito.verify(projectRepository, org.mockito.Mockito.never()).delete(any(Project.class));
    }

    @Test
    void deleteShouldRemoveWhenStatusAllowsIt() {
        Project p = projectInStatus(ProjectStatus.EM_ANALISE);
        when(projectRepository.findById(10L)).thenReturn(Optional.of(p));
        projectService.delete(10L);
        org.mockito.Mockito.verify(projectRepository).delete(p);
    }

    @Test
    void changeStatusShouldPropagateValidatorFailure() {
        Project p = projectInStatus(ProjectStatus.EM_ANALISE);
        when(projectRepository.findById(10L)).thenReturn(Optional.of(p));
        org.mockito.Mockito.doThrow(new InvalidStatusTransitionException(ProjectStatus.EM_ANALISE, ProjectStatus.EM_ANDAMENTO))
                .when(statusTransitionValidator).validate(ProjectStatus.EM_ANALISE, ProjectStatus.EM_ANDAMENTO);
        assertThatThrownBy(() -> projectService.changeStatus(10L, ProjectStatus.EM_ANDAMENTO))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void assignMembersShouldRejectNonFuncionario() {
        Project p = projectInStatus(ProjectStatus.EM_ANALISE);
        when(projectRepository.findById(10L)).thenReturn(Optional.of(p));
        when(memberService.resolve(99L)).thenReturn(member(99L, MemberRole.GERENTE));
        assertThatThrownBy(() -> projectService.assignMembers(10L, List.of(99L)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("funcionário");
    }

    @Test
    void assignMembersShouldRejectWhenMemberAlreadyOnThreeActiveProjects() {
        Project p = projectInStatus(ProjectStatus.EM_ANALISE);
        when(projectRepository.findById(10L)).thenReturn(Optional.of(p));
        when(memberService.resolve(2L)).thenReturn(employee);
        when(projectRepository.countActiveProjectsForMember(eq(2L), anyLong())).thenReturn(3L);
        assertThatThrownBy(() -> projectService.assignMembers(10L, List.of(2L)))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("3 projetos ativos");
    }

    @Test
    void findByIdShouldThrowWhenProjectMissing() {
        when(projectRepository.findById(404L)).thenReturn(Optional.empty());
        assertThatThrownBy(() -> projectService.findById(404L))
                .isInstanceOf(ResourceNotFoundException.class);
    }

    @Test
    void createShouldRejectWhenManagerAlreadyOnThreeActiveProjects() {
        ProjectRequestDTO req = request(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 4, 1), null);
        when(memberService.resolve(1L)).thenReturn(manager);
        when(projectRepository.countActiveProjectsForMember(eq(1L), org.mockito.ArgumentMatchers.isNull()))
                .thenReturn(3L);
        assertThatThrownBy(() -> projectService.create(req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("3 projetos ativos");
        org.mockito.Mockito.verify(projectRepository, org.mockito.Mockito.never()).save(any(Project.class));
    }

    @Test
    void updateShouldRejectWhenChangingToSaturatedManager() {
        Project p = projectInStatus(ProjectStatus.EM_ANALISE);
        when(projectRepository.findById(10L)).thenReturn(Optional.of(p));
        when(memberService.resolve(1L)).thenReturn(manager);
        when(projectRepository.countActiveProjectsForMember(1L, 10L)).thenReturn(3L);
        ProjectRequestDTO req = request(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 4, 1), null);
        assertThatThrownBy(() -> projectService.update(10L, req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("3 projetos ativos");
    }

    @Test
    void createShouldRejectWhenManagerIdBelongsToFuncionario() {
        ProjectRequestDTO req = request(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 4, 1), null);
        when(memberService.resolve(1L)).thenReturn(employee);
        assertThatThrownBy(() -> projectService.create(req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("não é gerente");
        org.mockito.Mockito.verify(projectRepository, org.mockito.Mockito.never()).save(any(Project.class));
    }

    @Test
    void createShouldRejectWhenManagerIdBelongsToOutro() {
        ProjectRequestDTO req = request(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 4, 1), null);
        when(memberService.resolve(1L)).thenReturn(member(1L, MemberRole.OUTRO));
        assertThatThrownBy(() -> projectService.create(req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("não é gerente");
        org.mockito.Mockito.verify(projectRepository, org.mockito.Mockito.never()).save(any(Project.class));
    }

    @Test
    void updateShouldRejectWhenManagerIdBelongsToFuncionario() {
        Project p = projectInStatus(ProjectStatus.EM_ANALISE);
        when(projectRepository.findById(10L)).thenReturn(Optional.of(p));
        when(memberService.resolve(1L)).thenReturn(employee);
        ProjectRequestDTO req = request(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 4, 1), null);
        assertThatThrownBy(() -> projectService.update(10L, req))
                .isInstanceOf(BusinessException.class)
                .hasMessageContaining("não é gerente");
    }

    @Test
    void updateShouldSkipManagerCapacityCheckWhenProjectIsTerminal() {
        Project p = projectInStatus(ProjectStatus.ENCERRADO);
        when(projectRepository.findById(10L)).thenReturn(Optional.of(p));
        when(memberService.resolve(1L)).thenReturn(manager);
        ProjectRequestDTO req = request(LocalDate.of(2025, 1, 1), LocalDate.of(2025, 4, 1), null);
        projectService.update(10L, req);
        org.mockito.Mockito.verify(projectRepository, org.mockito.Mockito.never())
                .countActiveProjectsForMember(anyLong(), anyLong());
    }

    private static Member member(long id, MemberRole role) {
        Member m = new Member();
        m.setId(id);
        m.setName("member-" + id);
        m.setAtribuicao(role.name().toLowerCase());
        m.setRole(role);
        return m;
    }

    private static Project projectInStatus(ProjectStatus status) {
        return Project.builder().id(10L).name("p").startDate(LocalDate.now())
                .expectedEndDate(LocalDate.now().plusMonths(1)).totalBudget(new BigDecimal("1000"))
                .status(status).members(new HashSet<>()).build();
    }

    private static ProjectRequestDTO request(LocalDate start, LocalDate expected, LocalDate actual) {
        return new ProjectRequestDTO("Project", start, expected, actual, new BigDecimal("1000"), null, 1L);
    }
}
