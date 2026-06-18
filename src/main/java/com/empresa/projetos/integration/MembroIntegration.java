package com.empresa.projetos.integration;

import com.empresa.projetos.dto.Membro;
import com.empresa.projetos.dto.MembroRequest;
import com.empresa.projetos.exception.ResourceNotFoundException;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;

@Component
public class MembroIntegration {

    private final Map<Long, Membro> membros = new ConcurrentHashMap<>();
    private final AtomicLong sequencia = new AtomicLong();

    public Membro criar(MembroRequest request) {
        long id = sequencia.incrementAndGet();
        Membro membro = new Membro(id, request.nome(), request.atribuicao());
        membros.put(id, membro);
        return membro;
    }

    public Membro consultar(Long id) {
        Membro membro = membros.get(id);
        if (membro == null) {
            throw new ResourceNotFoundException("Membro nao encontrado: " + id);
        }
        return membro;
    }
}
