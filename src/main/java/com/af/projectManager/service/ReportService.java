package com.af.projectManager.service;

import com.af.projectManager.domain.Project;
import com.af.projectManager.domain.ProjectStatus;
import com.af.projectManager.dto.PortfolioReportDTO;
import com.af.projectManager.repository.ProjectRepository;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ReportService {

    private final ProjectRepository projectRepository;

    public ReportService(ProjectRepository projectRepository) {
        this.projectRepository = projectRepository;
    }

    @Transactional(readOnly = true)
    public PortfolioReportDTO generate() {
        List<Project> all = projectRepository.findAll();
        Map<ProjectStatus, Long> countByStatus = new EnumMap<>(ProjectStatus.class);
        Map<ProjectStatus, BigDecimal> budgetByStatus = new EnumMap<>(ProjectStatus.class);
        for (ProjectStatus s : ProjectStatus.values()) {
            countByStatus.put(s, 0L);
            budgetByStatus.put(s, BigDecimal.ZERO);
        }
        for (Project p : all) {
            countByStatus.merge(p.getStatus(), 1L, Long::sum);
            budgetByStatus.merge(p.getStatus(), p.getTotalBudget(), BigDecimal::add);
        }
        long uniqueMembers = projectRepository.findAllDistinctMemberIds().size();
        return new PortfolioReportDTO(countByStatus, budgetByStatus, averageDurationOfClosedProjects(all), uniqueMembers);
    }

    private Double averageDurationOfClosedProjects(List<Project> projects) {
        List<Project> closed = projects.stream()
                .filter(p -> p.getStatus() == ProjectStatus.ENCERRADO)
                .filter(p -> p.getStartDate() != null && resolveEndDate(p) != null)
                .toList();
        if (closed.isEmpty()) {
            return null;
        }
        double totalDays = closed.stream()
                .mapToLong(p -> ChronoUnit.DAYS.between(p.getStartDate(), resolveEndDate(p)))
                .sum();
        return totalDays / closed.size();
    }

    private LocalDate resolveEndDate(Project p) {
        return p.getActualEndDate() != null ? p.getActualEndDate() : p.getExpectedEndDate();
    }
}
