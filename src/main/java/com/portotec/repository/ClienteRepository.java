package com.portotec.repository;

import com.portotec.model.Cliente;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Optional;

public interface ClienteRepository extends JpaRepository<Cliente, Long> {

    // Paginado porque a base de clientes cresce e a tela nunca precisa de tudo.
    Page<Cliente> findByNomeContainingIgnoreCase(String nome, Pageable pageable);

    Optional<Cliente> findByCpfCnpj(String cpfCnpj);

    boolean existsByCpfCnpj(String cpfCnpj);
}
