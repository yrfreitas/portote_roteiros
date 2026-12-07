package com.portotec.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Servico de referencia, com preco de tabela.
 *
 * Serve para preencher o item da ordem com um clique. O valor aqui e apenas
 * sugestao: o que vale na ordem e a copia gravada no item, porque reajuste
 * de tabela nao pode mudar o que ja foi cobrado.
 */
@Entity
@Table(name = "catalogo_servicos")
public class CatalogoServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome do servico e obrigatorio")
    @Size(max = 160)
    @Column(nullable = false, unique = true, length = 160)
    private String nome;

    @PositiveOrZero(message = "Valor nao pode ser negativo")
    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal valor = BigDecimal.ZERO;

    /* Servico descontinuado some das sugestoes mas continua existindo nas
       ordens antigas que o referenciaram. */
    @Column(nullable = false)
    private Boolean ativo = true;

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @PrePersist
    void aoCriar() {
        criadoEm = LocalDateTime.now();
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public String getNome() { return nome; }
    public void setNome(String nome) { this.nome = nome; }
    public BigDecimal getValor() { return valor; }
    public void setValor(BigDecimal valor) { this.valor = valor; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}
