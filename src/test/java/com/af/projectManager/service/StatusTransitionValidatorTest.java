package com.af.projectManager.service;

import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.af.projectManager.domain.ProjectStatus;
import com.af.projectManager.exception.InvalidStatusTransitionException;
import org.junit.jupiter.api.Test;

class StatusTransitionValidatorTest {

    private final StatusTransitionValidator validator = new StatusTransitionValidator();

    @Test
    void shouldAllowAdvancingOneStepInTheLinearFlow() {
        assertThatCode(() -> validator.validate(ProjectStatus.EM_ANALISE, ProjectStatus.ANALISE_REALIZADA))
                .doesNotThrowAnyException();
        assertThatCode(() -> validator.validate(ProjectStatus.PLANEJADO, ProjectStatus.EM_ANDAMENTO))
                .doesNotThrowAnyException();
        assertThatCode(() -> validator.validate(ProjectStatus.EM_ANDAMENTO, ProjectStatus.ENCERRADO))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldAllowCancelingFromAnyNonTerminalStatus() {
        assertThatCode(() -> validator.validate(ProjectStatus.EM_ANALISE, ProjectStatus.CANCELADO))
                .doesNotThrowAnyException();
        assertThatCode(() -> validator.validate(ProjectStatus.PLANEJADO, ProjectStatus.CANCELADO))
                .doesNotThrowAnyException();
        assertThatCode(() -> validator.validate(ProjectStatus.EM_ANDAMENTO, ProjectStatus.CANCELADO))
                .doesNotThrowAnyException();
    }

    @Test
    void shouldRejectSkippingSteps() {
        assertThatThrownBy(() -> validator.validate(ProjectStatus.EM_ANALISE, ProjectStatus.INICIADO))
                .isInstanceOf(InvalidStatusTransitionException.class);
        assertThatThrownBy(() -> validator.validate(ProjectStatus.ANALISE_REALIZADA, ProjectStatus.EM_ANDAMENTO))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void shouldRejectGoingBackwards() {
        assertThatThrownBy(() -> validator.validate(ProjectStatus.PLANEJADO, ProjectStatus.INICIADO))
                .isInstanceOf(InvalidStatusTransitionException.class);
        assertThatThrownBy(() -> validator.validate(ProjectStatus.EM_ANDAMENTO, ProjectStatus.EM_ANALISE))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void shouldRejectSelfTransition() {
        assertThatThrownBy(() -> validator.validate(ProjectStatus.PLANEJADO, ProjectStatus.PLANEJADO))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void shouldRejectTransitionsFromTerminalStatuses() {
        assertThatThrownBy(() -> validator.validate(ProjectStatus.ENCERRADO, ProjectStatus.EM_ANALISE))
                .isInstanceOf(InvalidStatusTransitionException.class);
        assertThatThrownBy(() -> validator.validate(ProjectStatus.CANCELADO, ProjectStatus.EM_ANALISE))
                .isInstanceOf(InvalidStatusTransitionException.class);
    }

    @Test
    void shouldRejectNullArguments() {
        assertThatThrownBy(() -> validator.validate(null, ProjectStatus.EM_ANALISE))
                .isInstanceOf(IllegalArgumentException.class);
        assertThatThrownBy(() -> validator.validate(ProjectStatus.EM_ANALISE, null))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
