package com.portotec.controller;

import com.portotec.model.Tecnico;
import com.portotec.service.TecnicoService;
import jakarta.validation.Valid;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/tecnicos")
public class TecnicoController {

    private final TecnicoService service;

    public TecnicoController(TecnicoService service) {
        this.service = service;
    }

    @GetMapping
    public List<Tecnico> listar() {
        return service.listarAtivos();
    }

    @GetMapping("/{id}")
    public Tecnico buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    @PostMapping
    public ResponseEntity<Tecnico> cadastrar(@Valid @RequestBody Tecnico tecnico) {
        Tecnico salvo = service.cadastrar(tecnico);
        return ResponseEntity
                .created(URI.create("/api/tecnicos/" + salvo.getId()))
                .body(salvo);
    }

    /* DELETE que desativa em vez de apagar: o verbo expressa a intencao de
       quem chama, e a regra de preservar historico fica no servico. */
    @DeleteMapping("/{id}")
    public Tecnico desativar(@PathVariable Long id) {
        return service.desativar(id);
    }
}
