package com.af.projectManager.domain;

import static org.assertj.core.api.Assertions.assertThat;

import org.junit.jupiter.api.Test;

class MemberRoleTest {

    @Test
    void shouldMapEmployeeAtribuicaoToFuncionario() {
        assertThat(MemberRole.fromAtribuicao("funcionario")).isEqualTo(MemberRole.FUNCIONARIO);
        assertThat(MemberRole.fromAtribuicao("funcionário")).isEqualTo(MemberRole.FUNCIONARIO);
        assertThat(MemberRole.fromAtribuicao("  Funcionario  ")).isEqualTo(MemberRole.FUNCIONARIO);
    }

    @Test
    void shouldMapManagerAtribuicaoToGerente() {
        assertThat(MemberRole.fromAtribuicao("gerente")).isEqualTo(MemberRole.GERENTE);
        assertThat(MemberRole.fromAtribuicao("GERENTE")).isEqualTo(MemberRole.GERENTE);
    }

    @Test
    void shouldFallBackToOutroForUnknownOrNullAtribuicao() {
        assertThat(MemberRole.fromAtribuicao(null)).isEqualTo(MemberRole.OUTRO);
        assertThat(MemberRole.fromAtribuicao("")).isEqualTo(MemberRole.OUTRO);
        assertThat(MemberRole.fromAtribuicao("estagiario")).isEqualTo(MemberRole.OUTRO);
    }
}
