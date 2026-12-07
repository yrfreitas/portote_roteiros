package com.portotec.repository;

import com.portotec.model.OrdemServico;
import com.portotec.model.StatusOrdemServico;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;

public interface OrdemServicoRepository extends JpaRepository<OrdemServico, Long> {

    Page<OrdemServico> findByStatus(StatusOrdemServico status, Pageable pageable);

    Page<OrdemServico> findByClienteId(Long clienteId, Pageable pageable);

    /* JOIN FETCH para carregar ordem, cliente e itens numa consulta so.
       Sem isso, montar a tela de detalhe dispara uma consulta por item
       (o problema N+1). */
    @Query("""
           SELECT DISTINCT o FROM OrdemServico o
             LEFT JOIN FETCH o.cliente
             LEFT JOIN FETCH o.itens
            WHERE o.id = :id
           """)
    Optional<OrdemServico> buscarComItens(Long id);
}
