package com.empresa.projetos.dto;

import com.empresa.projetos.entity.StatusProjeto;
import jakarta.validation.constraints.NotNull;

public record StatusUpdateRequest(@NotNull StatusProjeto status) {
}
