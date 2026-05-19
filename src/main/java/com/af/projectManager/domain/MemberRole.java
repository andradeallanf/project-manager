package com.af.projectManager.domain;

public enum MemberRole {
    FUNCIONARIO,
    GERENTE,
    OUTRO;

    public static MemberRole fromAtribuicao(String atribuicao) {
        if (atribuicao == null) {
            return OUTRO;
        }
        String normalized = atribuicao.trim().toLowerCase();
        return switch (normalized) {
            case "funcionario", "funcionário" -> FUNCIONARIO;
            case "gerente" -> GERENTE;
            default -> OUTRO;
        };
    }
}
