package com.portotec.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Item de uma ordem de servico: uma peca trocada ou um servico executado.
 *
 * A descricao e copiada no momento da inclusao, em vez de referenciar o
 * catalogo. E proposital: se o preco de um servico mudar no catalogo em
 * marco, a ordem fechada em janeiro tem de continuar mostrando o que foi
 * cobrado na epoca.
 */
@Entity
@Table(name = "ordem_servico_itens")
public class OrdemServicoItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* JsonIgnore evita recursao infinita ao serializar: a ordem lista os
       itens, e cada item apontaria de volta para a ordem. */
    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "ordem_servico_id", nullable = false)
    private OrdemServico ordemServico;

    @NotBlank(message = "Descricao do item e obrigatoria")
    @Size(max = 200)
    @Column(nullable = false, length = 200)
    private String descricao;

    @Positive(message = "Quantidade deve ser maior que zero")
    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantidade = BigDecimal.ONE;

    @PositiveOrZero(message = "Valor unitario nao pode ser negativo")
    @Column(name = "valor_unitario", nullable = false, precision = 12, scale = 2)
    private BigDecimal valorUnitario = BigDecimal.ZERO;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    void aoCriar() {
        criadoEm = LocalDateTime.now();
    }

    /** Subtotal calculado, nunca gravado: valor derivado nao se persiste. */
    public BigDecimal getSubtotal() {
        if (quantidade == null || valorUnitario == null) {
            return BigDecimal.ZERO;
        }
        return quantidade.multiply(valorUnitario);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public OrdemServico getOrdemServico() { return ordemServico; }
    public void setOrdemServico(OrdemServico ordemServico) { this.ordemServico = ordemServico; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public BigDecimal getQuantidade() { return quantidade; }
    public void setQuantidade(BigDecimal quantidade) { this.quantidade = quantidade; }
    public BigDecimal getValorUnitario() { return valorUnitario; }
    public void setValorUnitario(BigDecimal valorUnitario) { this.valorUnitario = valorUnitario; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}
