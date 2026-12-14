package com.portotec.repository;

import com.portotec.model.OrdemServico;
import com.portotec.model.StatusOrdemServico;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Long> {

    /* EntityGraph traz cliente e tecnico na mesma consulta da pagina.
       Sem isso, com open-in-view desligado, a serializacao da listagem
       estoura ao tocar num campo LAZY fora da transacao. */
    @Override
    @EntityGraph(attributePaths = {"cliente", "tecnico"})
    Page<OrdemServico> findAll(Pageable pageable);

    @EntityGraph(attributePaths = {"cliente", "tecnico"})
    Page<OrdemServico> findByStatus(StatusOrdemServico status, Pageable pageable);

    @EntityGraph(attributePaths = {"cliente", "tecnico"})
    Page<OrdemServico> findByClienteId(Long clienteId, Pageable pageable);

    /* JOIN FETCH para carregar ordem, cliente e itens numa consulta so.
       Sem isso, montar a tela de detalhe dispara uma consulta por item
       (o problema N+1). */
    @Query("""
           SELECT DISTINCT o FROM OrdemServico o
             LEFT JOIN FETCH o.cliente
             LEFT JOIN FETCH o.tecnico
             LEFT JOIN FETCH o.itens
            WHERE o.id = :id
           """)
    Optional<OrdemServico> buscarComItens(Long id);
}
