package com.empresa.projetos.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;

public record MembroRequest(
        @NotBlank String nome,
        @NotNull AtribuicaoMembro atribuicao
) {
}
