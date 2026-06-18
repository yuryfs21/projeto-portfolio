package com.empresa.projetos.dto;

import com.empresa.projetos.entity.StatusProjeto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Set;

public record ProjetoResponse(
        Long id,
        String nome,
        LocalDate dataInicio,
        LocalDate previsaoTermino,
        LocalDate dataRealTermino,
        BigDecimal orcamentoTotal,
        String descricao,
        Long gerenteId,
        StatusProjeto status,
        ClassificacaoRisco classificacaoRisco,
        Set<Long> membroIds
) {
}
