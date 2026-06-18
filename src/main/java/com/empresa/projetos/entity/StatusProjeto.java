package com.empresa.projetos.entity;

import java.util.List;

public enum StatusProjeto {

    EM_ANALISE,
    ANALISE_REALIZADA,
    ANALISE_APROVADA,
    INICIADO,
    PLANEJADO,
    EM_ANDAMENTO,
    ENCERRADO,
    CANCELADO;

    private static final List<StatusProjeto> FLUXO = List.of(
            EM_ANALISE,
            ANALISE_REALIZADA,
            ANALISE_APROVADA,
            INICIADO,
            PLANEJADO,
            EM_ANDAMENTO,
            ENCERRADO
    );

    public boolean isTerminal() {
        return this == ENCERRADO || this == CANCELADO;
    }

    public StatusProjeto proximo() {
        int atual = FLUXO.indexOf(this);
        if (atual < 0 || atual == FLUXO.size() - 1) {
            return null;
        }
        return FLUXO.get(atual + 1);
    }
}
