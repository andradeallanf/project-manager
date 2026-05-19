package com.af.projectManager.service;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.af.projectManager.domain.RiskLevel;
import java.math.BigDecimal;
import java.time.LocalDate;
import org.junit.jupiter.api.Test;

class RiskClassificationServiceTest {

    private final RiskClassificationService service = new RiskClassificationService();
    private final LocalDate start = LocalDate.of(2025, 1, 1);

    @Test
    void shouldClassifyAsLowRiskWhenBudgetAndDurationAreLow() {
        RiskLevel level = service.classify(new BigDecimal("100000.00"), start, start.plusMonths(3));
        assertThat(level).isEqualTo(RiskLevel.BAIXO);
    }

    @Test
    void shouldClassifyAsLowRiskOnTheLowerBudgetBoundary() {
        RiskLevel level = service.classify(new BigDecimal("99999.99"), start, start.plusMonths(2));
        assertThat(level).isEqualTo(RiskLevel.BAIXO);
    }

    @Test
    void shouldClassifyAsMediumRiskWhenBudgetIsAboveLowThreshold() {
        RiskLevel level = service.classify(new BigDecimal("100000.01"), start, start.plusMonths(3));
        assertThat(level).isEqualTo(RiskLevel.MEDIO);
    }

    @Test
    void shouldClassifyAsMediumRiskWhenDurationIsAboveLowMonths() {
        RiskLevel level = service.classify(new BigDecimal("50000.00"), start, start.plusMonths(4));
        assertThat(level).isEqualTo(RiskLevel.MEDIO);
    }

    @Test
    void shouldClassifyAsMediumRiskOnTheUpperBudgetBoundary() {
        RiskLevel level = service.classify(new BigDecimal("500000.00"), start, start.plusMonths(3));
        assertThat(level).isEqualTo(RiskLevel.MEDIO);
    }

    @Test
    void shouldClassifyAsHighRiskWhenBudgetIsAboveHighThreshold() {
        RiskLevel level = service.classify(new BigDecimal("500000.01"), start, start.plusMonths(3));
        assertThat(level).isEqualTo(RiskLevel.ALTO);
    }

    @Test
    void shouldClassifyAsHighRiskWhenDurationIsAboveMediumMonths() {
        RiskLevel level = service.classify(new BigDecimal("100000.00"), start, start.plusMonths(7));
        assertThat(level).isEqualTo(RiskLevel.ALTO);
    }

    @Test
    void shouldRejectNullArguments() {
        assertThatThrownBy(() -> service.classify(null, start, start.plusMonths(1)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.classify(BigDecimal.ONE, null, start.plusMonths(1)))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> service.classify(BigDecimal.ONE, start, null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
