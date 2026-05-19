package com.af.projectManager.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.Mockito.when;

import com.af.projectManager.domain.Project;
import com.af.projectManager.domain.ProjectStatus;
import com.af.projectManager.dto.PortfolioReportDTO;
import com.af.projectManager.repository.ProjectRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
class ReportServiceTest {

    @Mock ProjectRepository projectRepository;
    @InjectMocks ReportService reportService;

    @Test
    void shouldAggregateCountsAndBudgetsByStatus() {
        Project p1 = project(ProjectStatus.EM_ANALISE, new BigDecimal("1000"), null, null);
        Project p2 = project(ProjectStatus.EM_ANALISE, new BigDecimal("2500"), null, null);
        Project p3 = project(ProjectStatus.EM_ANDAMENTO, new BigDecimal("7000"), null, null);
        when(projectRepository.findAll()).thenReturn(List.of(p1, p2, p3));
        when(projectRepository.findAllDistinctMemberIds()).thenReturn(List.of());

        PortfolioReportDTO report = reportService.generate();

        assertThat(report.countByStatus().get(ProjectStatus.EM_ANALISE)).isEqualTo(2L);
        assertThat(report.countByStatus().get(ProjectStatus.EM_ANDAMENTO)).isEqualTo(1L);
        assertThat(report.countByStatus().get(ProjectStatus.ENCERRADO)).isEqualTo(0L);
        assertThat(report.budgetByStatus().get(ProjectStatus.EM_ANALISE))
                .isEqualByComparingTo(new BigDecimal("3500"));
        assertThat(report.budgetByStatus().get(ProjectStatus.EM_ANDAMENTO))
                .isEqualByComparingTo(new BigDecimal("7000"));
    }

    @Test
    void shouldReturnNullAverageDurationWhenNoClosedProjects() {
        when(projectRepository.findAll()).thenReturn(List.of(
                project(ProjectStatus.EM_ANALISE, BigDecimal.ZERO,
                        LocalDate.of(2025, 1, 1), LocalDate.of(2025, 2, 1))));
        when(projectRepository.findAllDistinctMemberIds()).thenReturn(List.of());
        assertThat(reportService.generate().averageDurationDaysOfClosedProjects()).isNull();
    }

    @Test
    void shouldComputeAverageDurationOfClosedProjectsUsingActualEndDate() {
        Project closed1 = project(ProjectStatus.ENCERRADO, new BigDecimal("100"),
                LocalDate.of(2025, 1, 1), LocalDate.of(2025, 1, 11)); // 10 days
        Project closed2 = project(ProjectStatus.ENCERRADO, new BigDecimal("100"),
                LocalDate.of(2025, 2, 1), LocalDate.of(2025, 2, 21)); // 20 days
        Project notClosed = project(ProjectStatus.EM_ANDAMENTO, new BigDecimal("100"),
                LocalDate.of(2025, 1, 1), LocalDate.of(2025, 3, 1));
        when(projectRepository.findAll()).thenReturn(List.of(closed1, closed2, notClosed));
        when(projectRepository.findAllDistinctMemberIds()).thenReturn(List.of(10L, 20L, 30L));

        PortfolioReportDTO report = reportService.generate();

        assertThat(report.averageDurationDaysOfClosedProjects()).isEqualTo(15.0);
        assertThat(report.uniqueMembersAllocated()).isEqualTo(3L);
    }

    @Test
    void shouldFallBackToExpectedEndDateWhenActualEndIsMissing() {
        Project closed = project(ProjectStatus.ENCERRADO, new BigDecimal("100"),
                LocalDate.of(2025, 1, 1), null);
        closed.setExpectedEndDate(LocalDate.of(2025, 1, 6)); // 5 days
        when(projectRepository.findAll()).thenReturn(List.of(closed));
        when(projectRepository.findAllDistinctMemberIds()).thenReturn(List.of());

        assertThat(reportService.generate().averageDurationDaysOfClosedProjects()).isEqualTo(5.0);
    }

    private static Project project(ProjectStatus status, BigDecimal budget,
                                   LocalDate start, LocalDate actualEnd) {
        return Project.builder()
                .id((long) (Math.random() * 10000))
                .name("p")
                .startDate(start != null ? start : LocalDate.of(2025, 1, 1))
                .expectedEndDate(LocalDate.of(2025, 6, 1))
                .actualEndDate(actualEnd)
                .totalBudget(budget)
                .status(status)
                .build();
    }
}
