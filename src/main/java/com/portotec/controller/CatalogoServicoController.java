package com.portotec.controller;

import com.portotec.model.CatalogoServico;
import com.portotec.service.CatalogoServicoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/servicos")
public class CatalogoServicoController {

    private final CatalogoServicoService service;

    public CatalogoServicoController(CatalogoServicoService service) {
        this.service = service;
    }

    @GetMapping
    public List<CatalogoServico> listar() {
        return service.listarAtivos();
    }

    @PostMapping
    public ResponseEntity<CatalogoServico> cadastrar(@Valid @RequestBody CatalogoServico servico) {
        CatalogoServico salvo = service.cadastrar(servico);
        return ResponseEntity
                .created(URI.create("/api/servicos/" + salvo.getId()))
                .body(salvo);
    }

    @DeleteMapping("/{id}")
    public CatalogoServico desativar(@PathVariable Long id) {
        return service.desativar(id);
    }
}
