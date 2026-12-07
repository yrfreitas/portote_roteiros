package com.portotec.controller;

import com.portotec.model.EstoqueItem;
import com.portotec.service.EstoqueService;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.net.URI;
import java.util.List;

@RestController
@RequestMapping("/api/estoque")
public class EstoqueController {

    private final EstoqueService service;

    public EstoqueController(EstoqueService service) {
        this.service = service;
    }

    @GetMapping
    public List<EstoqueItem> listar() {
        return service.listar();
    }

    /** Relatorio de reposicao: pecas que furaram o estoque minimo. */
    @GetMapping("/reposicao")
    public List<EstoqueItem> reposicao() {
        return service.abaixoDoMinimo();
    }

    @GetMapping("/{codigo}")
    public EstoqueItem buscar(@PathVariable String codigo) {
        return service.buscarPorCodigo(codigo);
    }

    @PostMapping
    public ResponseEntity<EstoqueItem> cadastrar(@Valid @RequestBody EstoqueItem item) {
        EstoqueItem salvo = service.cadastrar(item);
        return ResponseEntity
                .created(URI.create("/api/estoque/" + salvo.getCodigo()))
                .body(salvo);
    }

    /* Entrada e saida sao recursos proprios, nao um PUT no item. Movimentar
       estoque e um evento do negocio: tem motivo, origem e fica no extrato.
       Editar o saldo direto apagaria essa rastreabilidade. */
    @PostMapping("/{codigo}/entradas")
    public EstoqueItem darEntrada(@PathVariable String codigo,
                                  @Valid @RequestBody Entrada corpo) {
        return service.darEntrada(codigo, corpo.quantidade(), corpo.custoUnitario(),
                                  corpo.origem(), corpo.referencia());
    }

    @PostMapping("/{codigo}/saidas")
    public EstoqueItem darSaida(@PathVariable String codigo,
                                @Valid @RequestBody Saida corpo) {
        return service.darSaida(codigo, corpo.quantidade(), corpo.origem(), corpo.referencia());
    }

    @PostMapping("/{codigo}/ajustes")
    public EstoqueItem ajustar(@PathVariable String codigo,
                               @Valid @RequestBody Ajuste corpo) {
        return service.ajustar(codigo, corpo.saldoContado(), corpo.observacao());
    }

    /* Records como corpo da requisicao: imutaveis e sem getter escrito a
       mao, deixam explicito o que cada operacao aceita. */
    public record Entrada(@NotNull BigDecimal quantidade,
                          @NotNull BigDecimal custoUnitario,
                          String origem,
                          String referencia) { }

    public record Saida(@NotNull BigDecimal quantidade,
                        String origem,
                        String referencia) { }

    public record Ajuste(@NotNull BigDecimal saldoContado,
                         String observacao) { }
}
