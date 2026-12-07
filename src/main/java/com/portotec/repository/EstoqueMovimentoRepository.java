package com.portotec.repository;

import com.portotec.model.EstoqueMovimento;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface EstoqueMovimentoRepository extends JpaRepository<EstoqueMovimento, Long> {

    Page<EstoqueMovimento> findByItemIdOrderByCriadoEmDesc(Long itemId, Pageable pageable);
}
