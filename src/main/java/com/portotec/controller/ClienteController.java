package com.portotec.controller;

import com.portotec.model.Cliente;
import com.portotec.service.ClienteService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;

@RestController
@RequestMapping("/api/clientes")
public class ClienteController {

    private final ClienteService service;

    public ClienteController(ClienteService service) {
        this.service = service;
    }

    @GetMapping
    public Page<Cliente> listar(@RequestParam(required = false) String busca,
                                @PageableDefault(size = 20, sort = "nome") Pageable pagina) {
        return service.listar(busca, pagina);
    }

    @GetMapping("/{id}")
    public Cliente buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    /* 201 com Location: o cliente da API recebe onde o recurso passou a
       existir, sem precisar montar a URL por conta propria. */
    @PostMapping
    public ResponseEntity<Cliente> cadastrar(@Valid @RequestBody Cliente cliente) {
        Cliente salvo = service.cadastrar(cliente);
        return ResponseEntity
                .created(URI.create("/api/clientes/" + salvo.getId()))
                .body(salvo);
    }

    @PutMapping("/{id}")
    public Cliente atualizar(@PathVariable Long id, @Valid @RequestBody Cliente cliente) {
        return service.atualizar(id, cliente);
    }
}
