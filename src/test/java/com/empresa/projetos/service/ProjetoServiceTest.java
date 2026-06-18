package com.empresa.projetos.service;

import com.empresa.projetos.dto.AtribuicaoMembro;
import com.empresa.projetos.dto.Membro;
import com.empresa.projetos.dto.PortfolioSummaryResponse;
import com.empresa.projetos.dto.ProjetoRequest;
import com.empresa.projetos.entity.Projeto;
import com.empresa.projetos.entity.StatusProjeto;
import com.empresa.projetos.exception.BusinessException;
import com.empresa.projetos.integration.MembroIntegration;
import com.empresa.projetos.mapper.ProjetoMapper;
import com.empresa.projetos.repository.ProjetoRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.stream.Collectors;
import java.util.stream.LongStream;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyLong;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ProjetoServiceTest {

    @Mock
    private ProjetoRepository repository;

    @Mock
    private ProjetoMapper mapper;

    @Mock
    private MembroIntegration membroIntegration;

    @InjectMocks
    private ProjetoService service;

    private static final Long GERENTE_ID = 10L;

    private Projeto projetoComStatus(StatusProjeto status) {
        Projeto p = new Projeto();
        p.setId(1L);
        p.setNome("Projeto X");
        p.setOrcamentoTotal(new BigDecimal("100000"));
        p.setDataInicio(LocalDate.of(2025, 1, 1));
        p.setPrevisaoTermino(LocalDate.of(2025, 3, 1));
        p.setGerenteId(GERENTE_ID);
        p.setStatus(status);
        return p;
    }

    private ProjetoRequest request(LocalDate inicio, LocalDate previsao, LocalDate dataReal, Long gerenteId) {
        return new ProjetoRequest("Novo", inicio, previsao, dataReal,
                new BigDecimal("50000"), "desc", gerenteId);
    }

    private Membro gerente(Long id) {
        return new Membro(id, "Chefe", AtribuicaoMembro.GERENTE);
    }

    // ----- Criacao -----

    @Test
    void criarProjetoIniciaEmAnalise() {
        ProjetoRequest request = request(
                LocalDate.of(2025, 1, 1), LocalDate.of(2025, 3, 1), null, GERENTE_ID);

        when(membroIntegration.consultar(GERENTE_ID)).thenReturn(gerente(GERENTE_ID));
        when(mapper.toEntity(request)).thenReturn(new Projeto());
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.criar(request);

        ArgumentCaptor<Projeto> captor = ArgumentCaptor.forClass(Projeto.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(StatusProjeto.EM_ANALISE);
    }

    @Test
    void naoCriaProjetoComGerenteQueNaoEhGerente() {
        ProjetoRequest request = request(
                LocalDate.of(2025, 1, 1), LocalDate.of(2025, 3, 1), null, 99L);

        when(membroIntegration.consultar(99L))
                .thenReturn(new Membro(99L, "Func", AtribuicaoMembro.FUNCIONARIO));

        assertThatThrownBy(() -> service.criar(request))
                .isInstanceOf(BusinessException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void naoCriaProjetoComPrevisaoAnteriorAoInicio() {
        ProjetoRequest request = request(
                LocalDate.of(2025, 3, 1), LocalDate.of(2025, 1, 1), null, GERENTE_ID);

        assertThatThrownBy(() -> service.criar(request))
                .isInstanceOf(BusinessException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void naoCriaProjetoComDataRealAnteriorAoInicio() {
        ProjetoRequest request = request(
                LocalDate.of(2025, 1, 1), LocalDate.of(2025, 3, 1), LocalDate.of(2024, 12, 1), GERENTE_ID);

        assertThatThrownBy(() -> service.criar(request))
                .isInstanceOf(BusinessException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void atualizaProjetoComSucesso() {
        Projeto projeto = projetoComStatus(StatusProjeto.EM_ANALISE);
        ProjetoRequest request = request(
                LocalDate.of(2025, 1, 1), LocalDate.of(2025, 3, 1), null, GERENTE_ID);

        when(membroIntegration.consultar(GERENTE_ID)).thenReturn(gerente(GERENTE_ID));
        when(repository.findById(1L)).thenReturn(Optional.of(projeto));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.atualizar(1L, request);

        verify(repository).save(projeto);
    }

    @Test
    void buscaProjetoPorId() {
        Projeto projeto = projetoComStatus(StatusProjeto.EM_ANALISE);
        when(repository.findById(1L)).thenReturn(Optional.of(projeto));

        service.buscarPorId(1L);

        verify(mapper).toResponse(projeto);
    }

    @Test
    void desassociaMembroComSucesso() {
        Projeto projeto = projetoComStatus(StatusProjeto.EM_ANALISE);
        projeto.setMembroIds(new LinkedHashSet<>(Set.of(5L, 6L)));
        when(repository.findById(1L)).thenReturn(Optional.of(projeto));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.desassociarMembro(1L, 5L);

        assertThat(projeto.getMembroIds()).doesNotContain(5L).contains(6L);
    }

    // ----- Transicoes de status -----

    @Test
    void transicaoValidaAvancaUmaEtapa() {
        when(repository.findById(1L)).thenReturn(Optional.of(projetoComStatus(StatusProjeto.EM_ANALISE)));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.alterarStatus(1L, StatusProjeto.ANALISE_REALIZADA);

        ArgumentCaptor<Projeto> captor = ArgumentCaptor.forClass(Projeto.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(StatusProjeto.ANALISE_REALIZADA);
    }

    @Test
    void transicaoInvalidaNaoPodePularEtapas() {
        when(repository.findById(1L)).thenReturn(Optional.of(projetoComStatus(StatusProjeto.EM_ANALISE)));

        assertThatThrownBy(() -> service.alterarStatus(1L, StatusProjeto.INICIADO))
                .isInstanceOf(BusinessException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void cancelamentoPermitidoEmQualquerStatusNaoTerminal() {
        when(repository.findById(1L)).thenReturn(Optional.of(projetoComStatus(StatusProjeto.EM_ANDAMENTO)));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.alterarStatus(1L, StatusProjeto.CANCELADO);

        ArgumentCaptor<Projeto> captor = ArgumentCaptor.forClass(Projeto.class);
        verify(repository).save(captor.capture());
        assertThat(captor.getValue().getStatus()).isEqualTo(StatusProjeto.CANCELADO);
    }

    @Test
    void naoPermiteTransicaoAPartirDeStatusTerminal() {
        when(repository.findById(1L)).thenReturn(Optional.of(projetoComStatus(StatusProjeto.ENCERRADO)));

        assertThatThrownBy(() -> service.alterarStatus(1L, StatusProjeto.CANCELADO))
                .isInstanceOf(BusinessException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void naoIniciaProjetoSemMembros() {
        Projeto projeto = projetoComStatus(StatusProjeto.ANALISE_APROVADA);
        when(repository.findById(1L)).thenReturn(Optional.of(projeto));

        assertThatThrownBy(() -> service.alterarStatus(1L, StatusProjeto.INICIADO))
                .isInstanceOf(BusinessException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void iniciaProjetoComAoMenosUmMembro() {
        Projeto projeto = projetoComStatus(StatusProjeto.ANALISE_APROVADA);
        projeto.setMembroIds(new LinkedHashSet<>(Set.of(5L)));
        when(repository.findById(1L)).thenReturn(Optional.of(projeto));
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.alterarStatus(1L, StatusProjeto.INICIADO);

        assertThat(projeto.getStatus()).isEqualTo(StatusProjeto.INICIADO);
    }

    // ----- Exclusao -----

    @Test
    void naoExcluiProjetoIniciado() {
        when(repository.findById(1L)).thenReturn(Optional.of(projetoComStatus(StatusProjeto.INICIADO)));

        assertThatThrownBy(() -> service.excluir(1L))
                .isInstanceOf(BusinessException.class);

        verify(repository, never()).delete(any(Projeto.class));
    }

    @Test
    void excluiProjetoEmAnalise() {
        Projeto projeto = projetoComStatus(StatusProjeto.EM_ANALISE);
        when(repository.findById(1L)).thenReturn(Optional.of(projeto));

        service.excluir(1L);

        verify(repository).delete(projeto);
    }

    // ----- Associacao de membros -----

    @Test
    void naoAssociaMembroQueNaoEhFuncionario() {
        when(repository.findById(1L)).thenReturn(Optional.of(projetoComStatus(StatusProjeto.EM_ANALISE)));
        when(membroIntegration.consultar(99L)).thenReturn(new Membro(99L, "Chefe", AtribuicaoMembro.GERENTE));

        assertThatThrownBy(() -> service.associarMembro(1L, 99L))
                .isInstanceOf(BusinessException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void naoAssociaMembroEmProjetoEncerrado() {
        when(repository.findById(1L)).thenReturn(Optional.of(projetoComStatus(StatusProjeto.ENCERRADO)));

        assertThatThrownBy(() -> service.associarMembro(1L, 5L))
                .isInstanceOf(BusinessException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void associaFuncionarioComSucesso() {
        Projeto projeto = projetoComStatus(StatusProjeto.EM_ANALISE);
        when(repository.findById(1L)).thenReturn(Optional.of(projeto));
        when(membroIntegration.consultar(5L)).thenReturn(new Membro(5L, "Joao", AtribuicaoMembro.FUNCIONARIO));
        when(repository.contarProjetosAtivosDoMembro(anyLong(), any())).thenReturn(0L);
        when(repository.save(any())).thenAnswer(inv -> inv.getArgument(0));

        service.associarMembro(1L, 5L);

        assertThat(projeto.getMembroIds()).contains(5L);
    }

    @Test
    void naoRemoveUltimoMembroDoProjeto() {
        Projeto projeto = projetoComStatus(StatusProjeto.EM_ANALISE);
        projeto.setMembroIds(new LinkedHashSet<>(Set.of(5L)));
        when(repository.findById(1L)).thenReturn(Optional.of(projeto));

        assertThatThrownBy(() -> service.desassociarMembro(1L, 5L))
                .isInstanceOf(BusinessException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void naoAssociaAcimaDoMaximoDeMembros() {
        Projeto projeto = projetoComStatus(StatusProjeto.EM_ANALISE);
        Set<Long> dezMembros = LongStream.rangeClosed(1, 10).boxed().collect(Collectors.toCollection(LinkedHashSet::new));
        projeto.setMembroIds(dezMembros);

        when(repository.findById(1L)).thenReturn(Optional.of(projeto));
        when(membroIntegration.consultar(11L)).thenReturn(new Membro(11L, "Maria", AtribuicaoMembro.FUNCIONARIO));

        assertThatThrownBy(() -> service.associarMembro(1L, 11L))
                .isInstanceOf(BusinessException.class);

        verify(repository, never()).save(any());
    }

    @Test
    void naoAssociaMembroComTresProjetosSimultaneos() {
        Projeto projeto = projetoComStatus(StatusProjeto.EM_ANALISE);
        when(repository.findById(1L)).thenReturn(Optional.of(projeto));
        when(membroIntegration.consultar(5L)).thenReturn(new Membro(5L, "Joao", AtribuicaoMembro.FUNCIONARIO));
        when(repository.contarProjetosAtivosDoMembro(anyLong(), any())).thenReturn(3L);

        assertThatThrownBy(() -> service.associarMembro(1L, 5L))
                .isInstanceOf(BusinessException.class);

        verify(repository, never()).save(any());
    }

    // ----- Relatorio -----

    @Test
    void relatorioConsolidaQuantidadesOrcamentoMembrosEDuracao() {
        Projeto emAnalise = projetoComStatus(StatusProjeto.EM_ANALISE);
        emAnalise.setOrcamentoTotal(new BigDecimal("100000"));
        emAnalise.setMembroIds(new LinkedHashSet<>(Set.of(1L, 2L)));

        Projeto encerrado = projetoComStatus(StatusProjeto.ENCERRADO);
        encerrado.setOrcamentoTotal(new BigDecimal("300000"));
        encerrado.setDataInicio(LocalDate.of(2025, 1, 1));
        encerrado.setDataRealTermino(LocalDate.of(2025, 1, 11)); // 10 dias
        encerrado.setMembroIds(new LinkedHashSet<>(Set.of(2L, 3L)));

        when(repository.findAll()).thenReturn(List.of(emAnalise, encerrado));

        PortfolioSummaryResponse summary = service.portfolioSummary();

        assertThat(summary.quantidadePorStatus())
                .containsEntry(StatusProjeto.EM_ANALISE, 1L)
                .containsEntry(StatusProjeto.ENCERRADO, 1L);
        assertThat(summary.orcamentoPorStatus())
                .containsEntry(StatusProjeto.ENCERRADO, new BigDecimal("300000"));
        assertThat(summary.mediaDuracaoDiasEncerrados()).isEqualTo(10.0);
        assertThat(summary.membrosUnicosAlocados()).isEqualTo(3); // 1,2,3
    }
}
