package com.empresa.projetos.repository;

import com.empresa.projetos.entity.Projeto;
import com.empresa.projetos.entity.StatusProjeto;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.Collection;

public interface ProjetoRepository extends JpaRepository<Projeto, Long>, JpaSpecificationExecutor<Projeto> {

    @Query("""
            SELECT COUNT(p) FROM Projeto p
            JOIN p.membroIds m
            WHERE m = :membroId
              AND p.status NOT IN :statusEncerrados
            """)
    long contarProjetosAtivosDoMembro(@Param("membroId") Long membroId,
                                      @Param("statusEncerrados") Collection<StatusProjeto> statusEncerrados);
}
