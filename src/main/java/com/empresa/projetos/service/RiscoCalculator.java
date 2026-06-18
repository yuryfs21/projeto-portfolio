package com.empresa.projetos.service;

import com.empresa.projetos.dto.ClassificacaoRisco;
import com.empresa.projetos.entity.Projeto;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.time.temporal.ChronoUnit;

@Component
public class RiscoCalculator {

    private static final BigDecimal LIMITE_BAIXO = new BigDecimal("100000");
    private static final BigDecimal LIMITE_ALTO = new BigDecimal("500000");

    public ClassificacaoRisco classificar(Projeto projeto) {
        BigDecimal orcamento = projeto.getOrcamentoTotal();
        long meses = mesesDePrazo(projeto);

        if (orcamento.compareTo(LIMITE_ALTO) > 0 || meses > 6) {
            return ClassificacaoRisco.ALTO;
        }
        if (orcamento.compareTo(LIMITE_BAIXO) > 0 || meses > 3) {
            return ClassificacaoRisco.MEDIO;
        }
        return ClassificacaoRisco.BAIXO;
    }

    private long mesesDePrazo(Projeto projeto) {
        return ChronoUnit.MONTHS.between(projeto.getDataInicio(), projeto.getPrevisaoTermino());
    }
}
