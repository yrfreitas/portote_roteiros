package com.portotec.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Lancamento de entrada ou saida de uma peca.
 *
 * Esta tabela e o livro-razao do estoque: nenhuma linha e alterada nem
 * apagada depois de gravada. Se um lancamento foi errado, entra outro no
 * sentido contrario. Assim o saldo sempre pode ser reconstruido somando
 * os movimentos, e divergencia tem onde ser investigada.
 */
@Entity
@Table(name = "estoque_movimentos")
public class EstoqueMovimento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @JsonIgnore
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "item_id", nullable = false)
    private EstoqueItem item;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 10)
    private Tipo tipo;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal quantidade;

    /* Saldo depois do lancamento, gravado junto: permite auditar a conta
       sem recalcular a serie inteira. */
    @Column(name = "saldo_apos", nullable = false, precision = 12, scale = 3)
    private BigDecimal saldoApos;

    @Column(name = "custo_unitario", precision = 12, scale = 4)
    private BigDecimal custoUnitario;

    @Column(length = 40)
    private String origem;

    @Column(length = 80)
    private String referencia;

    @Column(length = 255)
    private String observacao;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    void aoCriar() {
        criadoEm = LocalDateTime.now();
    }

    public enum Tipo { ENTRADA, SAIDA, AJUSTE }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public EstoqueItem getItem() { return item; }
    public void setItem(EstoqueItem item) { this.item = item; }
    public Tipo getTipo() { return tipo; }
    public void setTipo(Tipo tipo) { this.tipo = tipo; }
    public BigDecimal getQuantidade() { return quantidade; }
    public void setQuantidade(BigDecimal quantidade) { this.quantidade = quantidade; }
    public BigDecimal getSaldoApos() { return saldoApos; }
    public void setSaldoApos(BigDecimal saldoApos) { this.saldoApos = saldoApos; }
    public BigDecimal getCustoUnitario() { return custoUnitario; }
    public void setCustoUnitario(BigDecimal custoUnitario) { this.custoUnitario = custoUnitario; }
    public String getOrigem() { return origem; }
    public void setOrigem(String origem) { this.origem = origem; }
    public String getReferencia() { return referencia; }
    public void setReferencia(String referencia) { this.referencia = referencia; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}
