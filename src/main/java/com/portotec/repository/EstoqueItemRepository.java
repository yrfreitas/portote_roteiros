package com.portotec.repository;

import com.portotec.model.EstoqueItem;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;

import java.util.List;
import java.util.Optional;

public interface EstoqueItemRepository extends JpaRepository<EstoqueItem, Long> {

    Optional<EstoqueItem> findByCodigoIgnoreCase(String codigo);

    boolean existsByCodigoIgnoreCase(String codigo);

    // Relatorio de reposicao: o que ja furou o minimo.
    @Query("SELECT i FROM EstoqueItem i WHERE i.saldo < i.estoqueMinimo ORDER BY i.codigo")
    List<EstoqueItem> buscarAbaixoDoMinimo();
}
