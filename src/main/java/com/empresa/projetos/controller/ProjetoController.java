package com.empresa.projetos.controller;

import com.empresa.projetos.dto.PortfolioSummaryResponse;
import com.empresa.projetos.dto.ProjetoRequest;
import com.empresa.projetos.dto.ProjetoResponse;
import com.empresa.projetos.dto.StatusUpdateRequest;
import com.empresa.projetos.entity.StatusProjeto;
import com.empresa.projetos.service.ProjetoService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PatchMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/projects")
@Tag(name = "Projetos", description = "Gestão de projetos do portfólio")
public class ProjetoController {

    private final ProjetoService service;

    public ProjetoController(ProjetoService service) {
        this.service = service;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria um novo projeto (inicia em EM_ANALISE)")
    public ProjetoResponse criar(@Valid @RequestBody ProjetoRequest request) {
        return service.criar(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Busca um projeto por id")
    public ProjetoResponse buscar(@PathVariable Long id) {
        return service.buscarPorId(id);
    }

    @GetMapping
    @Operation(summary = "Lista projetos com paginação, ordenação e filtros (nome, status, gerenteId)")
    public Page<ProjetoResponse> listar(@RequestParam(required = false) String nome,
                                        @RequestParam(required = false) StatusProjeto status,
                                        @RequestParam(required = false) Long gerenteId,
                                        Pageable pageable) {
        return service.listar(nome, status, gerenteId, pageable);
    }

    @PutMapping("/{id}")
    @Operation(summary = "Atualiza os dados de um projeto")
    public ProjetoResponse atualizar(@PathVariable Long id, @Valid @RequestBody ProjetoRequest request) {
        return service.atualizar(id, request);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Exclui um projeto (bloqueado em INICIADO, EM_ANDAMENTO e ENCERRADO)")
    public void excluir(@PathVariable Long id) {
        service.excluir(id);
    }

    @PatchMapping("/{id}/status")
    @Operation(summary = "Avança o status do projeto respeitando o fluxo (ou cancela)")
    public ProjetoResponse alterarStatus(@PathVariable Long id, @Valid @RequestBody StatusUpdateRequest request) {
        return service.alterarStatus(id, request.status());
    }

    @PostMapping("/{id}/members/{membroId}")
    @Operation(summary = "Associa um membro (FUNCIONARIO) ao projeto")
    public ProjetoResponse associarMembro(@PathVariable Long id, @PathVariable Long membroId) {
        return service.associarMembro(id, membroId);
    }

    @DeleteMapping("/{id}/members/{membroId}")
    @Operation(summary = "Remove um membro do projeto (mantendo o mínimo de 1)")
    public ResponseEntity<ProjetoResponse> desassociarMembro(@PathVariable Long id, @PathVariable Long membroId) {
        return ResponseEntity.ok(service.desassociarMembro(id, membroId));
    }

    @GetMapping("/portfolio-summary")
    @Operation(summary = "Relatório consolidado do portfólio")
    public PortfolioSummaryResponse portfolioSummary() {
        return service.portfolioSummary();
    }
}
