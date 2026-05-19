package com.af.projectManager.exception;

import com.af.projectManager.domain.ProjectStatus;

public class InvalidStatusTransitionException extends BusinessException {

    public InvalidStatusTransitionException(ProjectStatus from, ProjectStatus to) {
        super("Transição de status inválida: " + from + " -> " + to);
    }
}
