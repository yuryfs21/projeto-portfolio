package com.empresa.projetos.mapper;

import com.empresa.projetos.dto.ProjetoRequest;
import com.empresa.projetos.dto.ProjetoResponse;
import com.empresa.projetos.entity.Projeto;
import com.empresa.projetos.service.RiscoCalculator;
import org.mapstruct.BeanMapping;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.MappingTarget;
import org.mapstruct.NullValuePropertyMappingStrategy;
import org.springframework.beans.factory.annotation.Autowired;

@Mapper(componentModel = "spring")
public abstract class ProjetoMapper {

    @Autowired
    protected RiscoCalculator riscoCalculator;

    @Mapping(target = "classificacaoRisco", expression = "java(riscoCalculator.classificar(projeto))")
    public abstract ProjetoResponse toResponse(Projeto projeto);

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "membroIds", ignore = true)
    public abstract Projeto toEntity(ProjetoRequest request);

    @BeanMapping(nullValuePropertyMappingStrategy = NullValuePropertyMappingStrategy.IGNORE)
    @Mapping(target = "id", ignore = true)
    @Mapping(target = "status", ignore = true)
    @Mapping(target = "membroIds", ignore = true)
    public abstract void atualizar(@MappingTarget Projeto projeto, ProjetoRequest request);
}
