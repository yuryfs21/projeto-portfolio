package com.empresa.projetos.repository;

import com.empresa.projetos.entity.Projeto;
import com.empresa.projetos.entity.StatusProjeto;
import jakarta.persistence.criteria.Predicate;
import org.springframework.data.jpa.domain.Specification;

import java.util.ArrayList;
import java.util.List;

public final class ProjetoSpecification {

    private ProjetoSpecification() {
    }

    public static Specification<Projeto> comFiltros(String nome, StatusProjeto status, Long gerenteId) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();
            if (nome != null && !nome.isBlank()) {
                predicates.add(cb.like(cb.lower(root.get("nome")), "%" + nome.toLowerCase() + "%"));
            }
            if (status != null) {
                predicates.add(cb.equal(root.get("status"), status));
            }
            if (gerenteId != null) {
                predicates.add(cb.equal(root.get("gerenteId"), gerenteId));
            }
            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }
}
