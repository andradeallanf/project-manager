package com.af.projectManager.domain;

import java.util.List;
import java.util.Set;

public enum ProjectStatus {
    EM_ANALISE,
    ANALISE_REALIZADA,
    ANALISE_APROVADA,
    INICIADO,
    PLANEJADO,
    EM_ANDAMENTO,
    ENCERRADO,
    CANCELADO;

    private static final List<ProjectStatus> LINEAR_FLOW = List.of(
            EM_ANALISE,
            ANALISE_REALIZADA,
            ANALISE_APROVADA,
            INICIADO,
            PLANEJADO,
            EM_ANDAMENTO,
            ENCERRADO
    );

    private static final Set<ProjectStatus> BLOCKS_DELETION = Set.of(
            INICIADO,
            EM_ANDAMENTO,
            ENCERRADO
    );

    public static List<ProjectStatus> linearFlow() {
        return LINEAR_FLOW;
    }

    public boolean blocksDeletion() {
        return BLOCKS_DELETION.contains(this);
    }

    public boolean isTerminal() {
        return this == ENCERRADO || this == CANCELADO;
    }
}
