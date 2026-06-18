package com.empresa.projetos.dto;

import com.empresa.projetos.entity.StatusProjeto;

import java.math.BigDecimal;
import java.util.Map;

public record PortfolioSummaryResponse(
        Map<StatusProjeto, Long> quantidadePorStatus,
        Map<StatusProjeto, BigDecimal> orcamentoPorStatus,
        double mediaDuracaoDiasEncerrados,
        long membrosUnicosAlocados
) {
}
