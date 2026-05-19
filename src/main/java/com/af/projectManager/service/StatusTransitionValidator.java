package com.af.projectManager.service;

import com.af.projectManager.domain.ProjectStatus;
import com.af.projectManager.exception.InvalidStatusTransitionException;
import java.util.List;
import org.springframework.stereotype.Component;

/**
 * Validates a transition between two {@link ProjectStatus} values.
 *
 * The linear flow is fixed and cannot be skipped, however CANCELADO can be reached
 * from any non-terminal state.
 */
@Component
public class StatusTransitionValidator {

    public void validate(ProjectStatus from, ProjectStatus to) {
        if (from == null || to == null) {
            throw new IllegalArgumentException("Status atual e novo status são obrigatórios");
        }
        if (from == to) {
            throw new InvalidStatusTransitionException(from, to);
        }
        if (from.isTerminal()) {
            throw new InvalidStatusTransitionException(from, to);
        }
        if (to == ProjectStatus.CANCELADO) {
            return;
        }
        List<ProjectStatus> flow = ProjectStatus.linearFlow();
        int currentIndex = flow.indexOf(from);
        int targetIndex = flow.indexOf(to);
        if (currentIndex < 0 || targetIndex < 0 || targetIndex != currentIndex + 1) {
            throw new InvalidStatusTransitionException(from, to);
        }
    }
}
