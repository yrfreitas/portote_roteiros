package com.portotec.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Peca em estoque.
 *
 * Saldo e custo medio nao sao editados direto: sao resultado dos movimentos
 * de entrada e saida. Quem altera os dois e o EstoqueService, de forma que
 * todo numero tenha um movimento que o explique.
 */
@Entity
@Table(name = "estoque_itens")
public class EstoqueItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Codigo da peca e obrigatorio")
    @Size(max = 60)
    @Column(nullable = false, unique = true, length = 60)
    private String codigo;

    @Size(max = 200)
    private String descricao;

    @Size(max = 80)
    private String marca;

    @Size(max = 80)
    private String aparelho;

    @Size(max = 80)
    private String modelo;

    @Column(nullable = false, precision = 12, scale = 3)
    private BigDecimal saldo = BigDecimal.ZERO;

    /* Quatro casas: o custo medio e divisao, e arredondar cedo demais faz o
       erro crescer a cada entrada. O preco de venda, sim, fica em duas. */
    @Column(name = "custo_medio", nullable = false, precision = 12, scale = 4)
    private BigDecimal custoMedio = BigDecimal.ZERO;

    @PositiveOrZero(message = "Preco de venda nao pode ser negativo")
    @Column(name = "preco_venda", nullable = false, precision = 12, scale = 2)
    private BigDecimal precoVenda = BigDecimal.ZERO;

    @PositiveOrZero(message = "Estoque minimo nao pode ser negativo")
    @Column(name = "estoque_minimo", nullable = false, precision = 12, scale = 3)
    private BigDecimal estoqueMinimo = BigDecimal.ZERO;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    @PrePersist
    void aoCriar() {
        criadoEm = LocalDateTime.now();
    }

    @PreUpdate
    void aoAtualizar() {
        atualizadoEm = LocalDateTime.now();
    }

    /** Sinaliza reposicao na listagem do estoque. */
    public boolean isAbaixoDoMinimo() {
        return saldo != null && estoqueMinimo != null
                && saldo.compareTo(estoqueMinimo) < 0;
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getCodigo() { return codigo; }
    public void setCodigo(String codigo) { this.codigo = codigo; }
    public String getDescricao() { return descricao; }
    public void setDescricao(String descricao) { this.descricao = descricao; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getAparelho() { return aparelho; }
    public void setAparelho(String aparelho) { this.aparelho = aparelho; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public BigDecimal getSaldo() { return saldo; }
    public void setSaldo(BigDecimal saldo) { this.saldo = saldo; }
    public BigDecimal getCustoMedio() { return custoMedio; }
    public void setCustoMedio(BigDecimal custoMedio) { this.custoMedio = custoMedio; }
    public BigDecimal getPrecoVenda() { return precoVenda; }
    public void setPrecoVenda(BigDecimal precoVenda) { this.precoVenda = precoVenda; }
    public BigDecimal getEstoqueMinimo() { return estoqueMinimo; }
    public void setEstoqueMinimo(BigDecimal estoqueMinimo) { this.estoqueMinimo = estoqueMinimo; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
}
