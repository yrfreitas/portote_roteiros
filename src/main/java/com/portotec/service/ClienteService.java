package com.portotec.service;

import com.portotec.exception.RecursoNaoEncontradoException;
import com.portotec.exception.RegraDeNegocioException;
import com.portotec.model.Cliente;
import com.portotec.repository.ClienteRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class ClienteService {

    private final ClienteRepository repo;

    public ClienteService(ClienteRepository repo) {
        this.repo = repo;
    }

    @Transactional(readOnly = true)
    public Page<Cliente> listar(String busca, Pageable pagina) {
        if (busca == null || busca.isBlank()) {
            return repo.findAll(pagina);
        }
        return repo.findByNomeContainingIgnoreCase(busca.trim(), pagina);
    }

    @Transactional(readOnly = true)
    public Cliente buscar(Long id) {
        return repo.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", id));
    }

    @Transactional
    public Cliente cadastrar(Cliente cliente) {
        exigirDocumentoLivre(cliente.getCpfCnpj(), null);
        return repo.save(cliente);
    }

    @Transactional
    public Cliente atualizar(Long id, Cliente dados) {
        Cliente atual = buscar(id);
        exigirDocumentoLivre(dados.getCpfCnpj(), id);

        atual.setNome(dados.getNome());
        atual.setTipoPessoa(dados.getTipoPessoa());
        atual.setCpfCnpj(dados.getCpfCnpj());
        atual.setTelefone(dados.getTelefone());
        atual.setEmail(dados.getEmail());
        atual.setCep(dados.getCep());
        atual.setEndereco(dados.getEndereco());
        atual.setNumero(dados.getNumero());
        atual.setComplemento(dados.getComplemento());
        atual.setBairro(dados.getBairro());
        atual.setCidade(dados.getCidade());
        atual.setEstado(dados.getEstado());
        atual.setObservacao(dados.getObservacao());
        return repo.save(atual);
    }

    /* Documento duplicado cria cliente fantasma: o mesmo CPF vira duas
       fichas e o historico de atendimento se parte em duas. */
    private void exigirDocumentoLivre(String cpfCnpj, Long idAtual) {
        if (cpfCnpj == null || cpfCnpj.isBlank()) {
            return;
        }
        repo.findByCpfCnpj(cpfCnpj).ifPresent(existente -> {
            if (!existente.getId().equals(idAtual)) {
                throw new RegraDeNegocioException(
                        "Ja existe cliente com o documento " + cpfCnpj);
            }
        });
    }
}
