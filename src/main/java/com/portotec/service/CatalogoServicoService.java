package com.portotec.service;

import com.portotec.exception.RecursoNaoEncontradoException;
import com.portotec.exception.RegraDeNegocioException;
import com.portotec.model.CatalogoServico;
import com.portotec.repository.CatalogoServicoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CatalogoServicoService {

    private final CatalogoServicoRepository repo;

    public CatalogoServicoService(CatalogoServicoRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public List<CatalogoServico> listarAtivos() {
        return repo.findByAtivoTrueOrderByNome();
    }

    @Transactional(readOnly = true)
    public CatalogoServico buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Servico", id));
    }

    @Transactional
    public CatalogoServico cadastrar(CatalogoServico servico) {
        repo.findByNomeIgnoreCase(servico.getNome()).ifPresent(s -> {
            throw new RegraDeNegocioException("Ja existe servico chamado " + s.getNome());
        });
        return repo.save(servico);
    }

    @Transactional
    public CatalogoServico desativar(Long id) {
        CatalogoServico s = buscar(id);
        s.setAtivo(false);
        return repo.save(s);
    }
}
