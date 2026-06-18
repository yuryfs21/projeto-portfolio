package com.empresa.projetos.controller;

import com.empresa.projetos.dto.Membro;
import com.empresa.projetos.dto.MembroRequest;
import com.empresa.projetos.integration.MembroIntegration;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/members")
@Tag(name = "Membros", description = "Sistema externo de membros (mockado)")
public class MembroController {

    private final MembroIntegration membroIntegration;

    public MembroController(MembroIntegration membroIntegration) {
        this.membroIntegration = membroIntegration;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(summary = "Cria um membro no sistema externo")
    public Membro criar(@Valid @RequestBody MembroRequest request) {
        return membroIntegration.criar(request);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Consulta um membro por id")
    public Membro consultar(@PathVariable Long id) {
        return membroIntegration.consultar(id);
    }
}
