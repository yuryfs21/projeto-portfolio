package com.empresa.projetos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ProjetoRequest(
        @NotBlank String nome,
        @NotNull LocalDate dataInicio,
        @NotNull LocalDate previsaoTermino,
        LocalDate dataRealTermino,
        @NotNull @Positive BigDecimal orcamentoTotal,
        String descricao,
        @NotNull Long gerenteId
) {
}
