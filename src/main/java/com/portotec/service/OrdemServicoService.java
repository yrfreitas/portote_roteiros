package com.portotec.service;

import com.portotec.exception.RecursoNaoEncontradoException;
import com.portotec.exception.RegraDeNegocioException;
import com.portotec.model.*;
import com.portotec.repository.ClienteRepository;
import com.portotec.repository.OrdemServicoRepository;
import com.portotec.repository.TecnicoRepository;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;

/**
 * Regras da ordem de servico.
 *
 * Duas decisoes definem este servico:
 *
 * 1. A mudanca de estado passa obrigatoriamente pela maquina de estados.
 *    Nenhum caminho grava status direto.
 * 2. Ordem em estado final e imutavel. Depois de entregue ou cancelada,
 *    nao se mexe em item nem em valor, porque o documento ja foi para o
 *    cliente e alterar depois descola o papel do sistema.
 */
@Service
public class OrdemServicoService {

    private final OrdemServicoRepository ordens;
    private final ClienteRepository clientes;
    private final TecnicoRepository tecnicos;

    public OrdemServicoService(OrdemServicoRepository ordens,
                               ClienteRepository clientes,
                               TecnicoRepository tecnicos) {
        this.ordens = ordens;
        this.clientes = clientes;
        this.tecnicos = tecnicos;
    }

    @Transactional(readOnly = true)
    public Page<OrdemServico> listar(StatusOrdemServico status, Pageable pagina) {
        return status == null ? ordens.findAll(pagina) : ordens.findByStatus(status, pagina);
    }

    @Transactional(readOnly = true)
    public OrdemServico buscar(Long id) {
        return ordens.buscarComItens(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Ordem de servico", id));
    }

    @Transactional
    public OrdemServico abrir(Long clienteId, OrdemServico dados) {
        Cliente cliente = clientes.findById(clienteId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Cliente", clienteId));

        dados.setCliente(cliente);
        dados.setStatus(StatusOrdemServico.ABERTA);
        return ordens.save(dados);
    }

    /**
     * Muda o estado da ordem, respeitando as transicoes validas.
     *
     * A mensagem de recusa lista os destinos possiveis de proposito: quem
     * chama a API descobre o caminho certo sem precisar abrir o codigo.
     */
    @Transactional
    public OrdemServico mudarStatus(Long id, StatusOrdemServico novo) {
        OrdemServico ordem = buscar(id);
        StatusOrdemServico atual = ordem.getStatus();

        if (atual == novo) {
            return ordem;
        }
        if (!atual.podeIrPara(novo)) {
            throw new RegraDeNegocioException(
                    "Transicao invalida: " + atual + " para " + novo
                    + ". A partir de " + atual + " sao possiveis: " + atual.proximosPossiveis());
        }

        ordem.setStatus(novo);
        if (novo.ehFinal()) {
            ordem.setEncerradoEm(LocalDateTime.now());
        }
        return ordens.save(ordem);
    }

    @Transactional
    public OrdemServico atribuirTecnico(Long id, Long tecnicoId) {
        OrdemServico ordem = buscar(id);
        exigirEmAberto(ordem);

        Tecnico tecnico = tecnicos.findById(tecnicoId)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Tecnico", tecnicoId));

        if (Boolean.FALSE.equals(tecnico.getAtivo())) {
            throw new RegraDeNegocioException("Tecnico " + tecnico.getNome() + " esta inativo");
        }

        ordem.setTecnico(tecnico);
        return ordens.save(ordem);
    }

    @Transactional
    public OrdemServico adicionarItem(Long id, OrdemServicoItem item) {
        OrdemServico ordem = buscar(id);
        exigirEmAberto(ordem);
        ordem.adicionarItem(item);
        return ordens.save(ordem);
    }

    @Transactional
    public OrdemServico removerItem(Long id, Long itemId) {
        OrdemServico ordem = buscar(id);
        exigirEmAberto(ordem);

        OrdemServicoItem alvo = ordem.getItens().stream()
                .filter(i -> i.getId().equals(itemId))
                .findFirst()
                .orElseThrow(() -> new RecursoNaoEncontradoException("Item da ordem", itemId));

        ordem.removerItem(alvo);
        return ordens.save(ordem);
    }

    private void exigirEmAberto(OrdemServico ordem) {
        if (ordem.getStatus().ehFinal()) {
            throw new RegraDeNegocioException(
                    "Ordem " + ordem.getId() + " esta " + ordem.getStatus()
                    + " e nao aceita mais alteracao");
        }
    }
}
