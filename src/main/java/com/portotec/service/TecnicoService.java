package com.portotec.service;

import com.portotec.exception.RecursoNaoEncontradoException;
import com.portotec.model.Tecnico;
import com.portotec.repository.TecnicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class TecnicoService {

    private final TecnicoRepository repo;

    public TecnicoService(TecnicoRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<Tecnico> listarAtivos() {
        return repo.findByAtivoTrueOrderByNome();
    }

    @Transactional(readOnly = true)
    public Tecnico buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tecnico", id));
    }

    @Transactional
    public Tecnico cadastrar(Tecnico tecnico) {
        return repo.save(tecnico);
    }

    /* Desligamento nunca apaga: o tecnico aparece no historico de ordens
       antigas, e remover a linha deixaria esse historico sem autor. */
    @Transactional
    public Tecnico desativar(Long id) {
        Tecnico t = buscar(id);
        t.setAtivo(false);
        return repo.save(t);
    }
}
