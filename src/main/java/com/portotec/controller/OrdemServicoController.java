package com.portotec.controller;

import com.portotec.model.OrdemServico;
import com.portotec.model.OrdemServicoItem;
import com.portotec.model.StatusOrdemServico;
import com.portotec.service.OrdemServicoService;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.LinkedHashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/ordens")
public class OrdemServicoController {

    private final OrdemServicoService service;

    public OrdemServicoController(OrdemServicoService service) {
        this.service = service;
    }

    @GetMapping
    public Page<OrdemServico> listar(
            @RequestParam(required = false) StatusOrdemServico status,
            @PageableDefault(size = 20, sort = "criadoEm") Pageable pagina) {
        return service.listar(status, pagina);
    }

    @GetMapping("/{id}")
    public OrdemServico buscar(@PathVariable Long id) {
        return service.buscar(id);
    }

    /**
     * Total e proximos estados vao num recurso separado porque a tela de
     * acompanhamento consulta isso em intervalo curto e nao precisa trazer
     * a ordem inteira com todos os itens a cada atualizacao.
     */
    @GetMapping("/{id}/resumo")
    public Map<String, Object> resumo(@PathVariable Long id) {
        OrdemServico ordem = service.buscar(id);
        Map<String, Object> corpo = new LinkedHashMap<>();
        corpo.put("id", ordem.getId());
        corpo.put("status", ordem.getStatus());
        corpo.put("proximosStatus", ordem.getStatus().proximosPossiveis());
        corpo.put("quantidadeItens", ordem.getItens().size());
        corpo.put("total", ordem.getTotal());
        return corpo;
    }

    @PostMapping
    public ResponseEntity<OrdemServico> abrir(@RequestParam Long clienteId,
                                              @Valid @RequestBody OrdemServico ordem) {
        OrdemServico salva = service.abrir(clienteId, ordem);
        return ResponseEntity
                .created(URI.create("/api/ordens/" + salva.getId()))
                .body(salva);
    }

    /* PATCH, e nao PUT: a mudanca de estado altera um aspecto da ordem,
       nao substitui o recurso inteiro. */
    @PatchMapping("/{id}/status")
    public OrdemServico mudarStatus(@PathVariable Long id,
                                    @RequestParam StatusOrdemServico novo) {
        return service.mudarStatus(id, novo);
    }

    @PatchMapping("/{id}/tecnico")
    public OrdemServico atribuirTecnico(@PathVariable Long id, @RequestParam Long tecnicoId) {
        return service.atribuirTecnico(id, tecnicoId);
    }

    @PostMapping("/{id}/itens")
    public OrdemServico adicionarItem(@PathVariable Long id,
                                      @Valid @RequestBody OrdemServicoItem item) {
        return service.adicionarItem(id, item);
    }

    @DeleteMapping("/{id}/itens/{itemId}")
    public OrdemServico removerItem(@PathVariable Long id, @PathVariable Long itemId) {
        return service.removerItem(id, itemId);
    }

    /** Total da ordem isolado, para o rodape do orcamento. */
    @GetMapping("/{id}/total")
    public BigDecimal total(@PathVariable Long id) {
        return service.buscar(id).getTotal();
    }
}
