package com.empresa.projetos.service;

import com.empresa.projetos.dto.ClassificacaoRisco;
import com.empresa.projetos.entity.Projeto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class RiscoCalculatorTest {

    private final RiscoCalculator calculator = new RiscoCalculator();

    private Projeto projeto(String orcamento, int mesesDePrazo) {
        Projeto p = new Projeto();
        p.setOrcamentoTotal(new BigDecimal(orcamento));
        p.setDataInicio(LocalDate.of(2025, 1, 1));
        p.setPrevisaoTermino(LocalDate.of(2025, 1, 1).plusMonths(mesesDePrazo));
        return p;
    }

    @Test
    void baixoQuandoOrcamentoEPrazoBaixos() {
        assertThat(calculator.classificar(projeto("100000", 3))).isEqualTo(ClassificacaoRisco.BAIXO);
    }

    @Test
    void medioPorOrcamento() {
        assertThat(calculator.classificar(projeto("200000", 1))).isEqualTo(ClassificacaoRisco.MEDIO);
    }

    @Test
    void medioPorPrazo() {
        assertThat(calculator.classificar(projeto("50000", 5))).isEqualTo(ClassificacaoRisco.MEDIO);
    }

    @Test
    void altoPorOrcamento() {
        assertThat(calculator.classificar(projeto("600000", 1))).isEqualTo(ClassificacaoRisco.ALTO);
    }

    @Test
    void altoPorPrazo() {
        assertThat(calculator.classificar(projeto("50000", 7))).isEqualTo(ClassificacaoRisco.ALTO);
    }

    @Test
    void riscoMaisGraveVenceEmCasoDeConflito() {
        // orcamento sugere baixo, prazo sugere alto -> vence ALTO
        assertThat(calculator.classificar(projeto("50000", 7))).isEqualTo(ClassificacaoRisco.ALTO);
    }

    @Test
    void fronteiraSeisMesesEhMedio() {
        assertThat(calculator.classificar(projeto("50000", 6))).isEqualTo(ClassificacaoRisco.MEDIO);
    }

    @Test
    void fronteiraQuinhentosMilEhMedio() {
        assertThat(calculator.classificar(projeto("500000", 1))).isEqualTo(ClassificacaoRisco.MEDIO);
    }
}
