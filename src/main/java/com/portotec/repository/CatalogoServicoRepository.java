package com.portotec.repository;

import com.portotec.model.CatalogoServico;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.Optional;

public interface CatalogoServicoRepository extends JpaRepository<CatalogoServico, Long> {

    List<CatalogoServico> findByAtivoTrueOrderByNome();

    Optional<CatalogoServico> findByNomeIgnoreCase(String nome);
}
