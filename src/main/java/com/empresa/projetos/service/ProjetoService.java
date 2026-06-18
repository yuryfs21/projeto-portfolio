package com.empresa.projetos.service;

import com.empresa.projetos.dto.AtribuicaoMembro;
import com.empresa.projetos.dto.Membro;
import com.empresa.projetos.dto.PortfolioSummaryResponse;
import com.empresa.projetos.dto.ProjetoRequest;
import com.empresa.projetos.dto.ProjetoResponse;
import com.empresa.projetos.entity.Projeto;
import com.empresa.projetos.entity.StatusProjeto;
import com.empresa.projetos.exception.BusinessException;
import com.empresa.projetos.exception.ResourceNotFoundException;
import com.empresa.projetos.integration.MembroIntegration;
import com.empresa.projetos.mapper.ProjetoMapper;
import com.empresa.projetos.repository.ProjetoRepository;
import com.empresa.projetos.repository.ProjetoSpecification;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

@Service
@Transactional
public class ProjetoService {

    private static final int MAX_MEMBROS = 10;
    private static final int MIN_MEMBROS = 1;
    private static final int MAX_PROJETOS_SIMULTANEOS = 3;

    private static final Set<StatusProjeto> STATUS_QUE_BLOQUEIAM_EXCLUSAO =
            Set.of(StatusProjeto.INICIADO, StatusProjeto.EM_ANDAMENTO, StatusProjeto.ENCERRADO);

    private static final Set<StatusProjeto> STATUS_ENCERRADOS =
            Set.of(StatusProjeto.ENCERRADO, StatusProjeto.CANCELADO);

    private final ProjetoRepository repository;
    private final ProjetoMapper mapper;
    private final MembroIntegration membroIntegration;

    public ProjetoService(ProjetoRepository repository,
                          ProjetoMapper mapper,
                          MembroIntegration membroIntegration) {
        this.repository = repository;
        this.mapper = mapper;
        this.membroIntegration = membroIntegration;
    }

    public ProjetoResponse criar(ProjetoRequest request) {
        validarDatas(request);
        validarGerente(request.gerenteId());

        Projeto projeto = mapper.toEntity(request);
        projeto.setStatus(StatusProjeto.EM_ANALISE);
        return mapper.toResponse(repository.save(projeto));
    }

    public ProjetoResponse atualizar(Long id, ProjetoRequest request) {
        validarDatas(request);
        validarGerente(request.gerenteId());

        Projeto projeto = buscarEntidade(id);
        mapper.atualizar(projeto, request);
        return mapper.toResponse(repository.save(projeto));
    }

    @Transactional(readOnly = true)
    public ProjetoResponse buscarPorId(Long id) {
        return mapper.toResponse(buscarEntidade(id));
    }

    @Transactional(readOnly = true)
    public Page<ProjetoResponse> listar(String nome, StatusProjeto status, Long gerenteId, Pageable pageable) {
        return repository.findAll(ProjetoSpecification.comFiltros(nome, status, gerenteId), pageable)
                .map(mapper::toResponse);
    }

    public void excluir(Long id) {
        Projeto projeto = buscarEntidade(id);
        if (STATUS_QUE_BLOQUEIAM_EXCLUSAO.contains(projeto.getStatus())) {
            throw new BusinessException("Projeto no status " + projeto.getStatus() + " não pode ser excluído");
        }
        repository.delete(projeto);
    }

    public ProjetoResponse alterarStatus(Long id, StatusProjeto novoStatus) {
        Projeto projeto = buscarEntidade(id);
        validarTransicao(projeto, novoStatus);
        projeto.setStatus(novoStatus);
        return mapper.toResponse(repository.save(projeto));
    }

    public ProjetoResponse associarMembro(Long projetoId, Long membroId) {
        Projeto projeto = buscarEntidade(projetoId);

        if (projeto.getStatus().isTerminal()) {
            throw new BusinessException(
                    "Não é possível associar membros a um projeto no status " + projeto.getStatus());
        }

        Membro membro = membroIntegration.consultar(membroId);
        if (membro.atribuicao() != AtribuicaoMembro.FUNCIONARIO) {
            throw new BusinessException("Apenas membros com atribuição FUNCIONARIO podem ser associados");
        }
        if (projeto.getMembroIds().contains(membroId)) {
            throw new BusinessException("Membro já associado a este projeto");
        }
        if (projeto.getMembroIds().size() >= MAX_MEMBROS) {
            throw new BusinessException("Projeto já atingiu o máximo de " + MAX_MEMBROS + " membros");
        }
        long projetosAtivos = repository.contarProjetosAtivosDoMembro(membroId, STATUS_ENCERRADOS);
        if (projetosAtivos >= MAX_PROJETOS_SIMULTANEOS) {
            throw new BusinessException(
                    "Membro já participa de " + MAX_PROJETOS_SIMULTANEOS + " projetos simultâneos");
        }

        projeto.getMembroIds().add(membroId);
        return mapper.toResponse(repository.save(projeto));
    }

    public ProjetoResponse desassociarMembro(Long projetoId, Long membroId) {
        Projeto projeto = buscarEntidade(projetoId);
        if (!projeto.getMembroIds().contains(membroId)) {
            throw new BusinessException("Membro não está associado a este projeto");
        }
        if (projeto.getMembroIds().size() <= MIN_MEMBROS) {
            throw new BusinessException("Projeto deve manter no mínimo " + MIN_MEMBROS + " membro");
        }
        projeto.getMembroIds().remove(membroId);
        return mapper.toResponse(repository.save(projeto));
    }

    @Transactional(readOnly = true)
    public PortfolioSummaryResponse portfolioSummary() {
        List<Projeto> projetos = repository.findAll();

        Map<StatusProjeto, Long> quantidadePorStatus = new EnumMap<>(StatusProjeto.class);
        Map<StatusProjeto, BigDecimal> orcamentoPorStatus = new EnumMap<>(StatusProjeto.class);
        Set<Long> membrosUnicos = new TreeSet<>();

        long encerrados = 0;
        long somaDuracaoDias = 0;

        for (Projeto projeto : projetos) {
            StatusProjeto status = projeto.getStatus();
            quantidadePorStatus.merge(status, 1L, Long::sum);
            orcamentoPorStatus.merge(status, projeto.getOrcamentoTotal(), BigDecimal::add);
            membrosUnicos.addAll(projeto.getMembroIds());

            if (status == StatusProjeto.ENCERRADO && projeto.getDataRealTermino() != null) {
                encerrados++;
                somaDuracaoDias += ChronoUnit.DAYS.between(projeto.getDataInicio(), projeto.getDataRealTermino());
            }
        }

        double mediaDuracao = encerrados == 0 ? 0 : (double) somaDuracaoDias / encerrados;

        return new PortfolioSummaryResponse(
                quantidadePorStatus,
                orcamentoPorStatus,
                mediaDuracao,
                membrosUnicos.size()
        );
    }

    private void validarDatas(ProjetoRequest request) {
        if (request.previsaoTermino().isBefore(request.dataInicio())) {
            throw new BusinessException("A previsão de término não pode ser anterior à data de início");
        }
        LocalDate dataReal = request.dataRealTermino();
        if (dataReal != null && dataReal.isBefore(request.dataInicio())) {
            throw new BusinessException("A data real de término não pode ser anterior à data de início");
        }
    }

    private void validarGerente(Long gerenteId) {
        Membro gerente = membroIntegration.consultar(gerenteId);
        if (gerente.atribuicao() != AtribuicaoMembro.GERENTE) {
            throw new BusinessException(
                    "O gerente responsável deve ser um membro com atribuição GERENTE");
        }
    }

    private void validarTransicao(Projeto projeto, StatusProjeto novo) {
        StatusProjeto atual = projeto.getStatus();
        if (atual == novo) {
            throw new BusinessException("Projeto já está no status " + novo);
        }
        if (atual.isTerminal()) {
            throw new BusinessException("Projeto no status " + atual + " não permite novas transições");
        }
        if (novo == StatusProjeto.CANCELADO) {
            return;
        }
        if (novo != atual.proximo()) {
            throw new BusinessException(
                    "Transição inválida: de " + atual + " só é permitido avançar para " + atual.proximo());
        }
        if (novo == StatusProjeto.INICIADO && projeto.getMembroIds().isEmpty()) {
            throw new BusinessException(
                    "O projeto precisa de pelo menos " + MIN_MEMBROS + " membro alocado para ser iniciado");
        }
    }

    private Projeto buscarEntidade(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Projeto não encontrado: " + id));
    }
}
