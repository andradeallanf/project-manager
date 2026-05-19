package com.af.projectManager.service;

import com.af.projectManager.domain.Project;
import com.af.projectManager.domain.RiskLevel;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.springframework.stereotype.Service;

/**
 * Calculates the risk level of a project from its budget and duration.
 *
 * Rules:
 * - BAIXO: budget <= 100.000 AND duration <= 3 months
 * - MEDIO: budget in (100.000, 500.000] OR duration in (3 months, 6 months]
 * - ALTO:  budget >  500.000 OR duration > 6 months
 */
@Service
public class RiskClassificationService {

    static final BigDecimal LOW_BUDGET_THRESHOLD = new BigDecimal("100000.00");
    static final BigDecimal HIGH_BUDGET_THRESHOLD = new BigDecimal("500000.00");
    static final int LOW_DURATION_MAX_MONTHS = 3;
    static final int MEDIUM_DURATION_MAX_MONTHS = 6;

    public RiskLevel classify(Project project) {
        return classify(project.getTotalBudget(), project.getStartDate(), project.getExpectedEndDate());
    }

    public RiskLevel classify(BigDecimal budget, LocalDate startDate, LocalDate expectedEndDate) {
        if (budget == null || startDate == null || expectedEndDate == null) {
            throw new IllegalArgumentException("Budget, data inicial e prevista são obrigatórios para classificar risco");
        }
        if (isHighRisk(budget, startDate, expectedEndDate)) {
            return RiskLevel.ALTO;
        }
        if (isMediumRisk(budget, startDate, expectedEndDate)) {
            return RiskLevel.MEDIO;
        }
        return RiskLevel.BAIXO;
    }

    private boolean isHighRisk(BigDecimal budget, LocalDate start, LocalDate end) {
        boolean budgetAboveHigh = budget.compareTo(HIGH_BUDGET_THRESHOLD) > 0;
        boolean durationAboveMedium = end.isAfter(start.plusMonths(MEDIUM_DURATION_MAX_MONTHS));
        return budgetAboveHigh || durationAboveMedium;
    }

    private boolean isMediumRisk(BigDecimal budget, LocalDate start, LocalDate end) {
        boolean budgetInMediumRange = budget.compareTo(LOW_BUDGET_THRESHOLD) > 0
                && budget.compareTo(HIGH_BUDGET_THRESHOLD) <= 0;
        boolean durationAboveLow = end.isAfter(start.plusMonths(LOW_DURATION_MAX_MONTHS));
        return budgetInMediumRange || durationAboveLow;
    }
}
