package com.portotec.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.time.LocalDateTime;

/**
 * Tecnico de campo.
 *
 * A cor existe para identificar o tecnico no mapa de rotas: cada um recebe
 * uma cor fixa, e a leitura do dia inteiro acontece sem precisar de legenda.
 */
@Entity
@Table(name = "tecnicos")
public class Tecnico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Nome do tecnico e obrigatorio")
    @Column(nullable = false, length = 120)
    private String nome;

    @Pattern(regexp = "^#[0-9a-fA-F]{6}$", message = "Cor deve estar no formato #RRGGBB")
    @Column(nullable = false, length = 7)
    private String cor = "#1a6fd4";

    /* Tecnico nunca e apagado: ele aparece no historico de ordens antigas.
       Desligamento vira ativo = false. */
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
    public String getCor() { return cor; }
    public void setCor(String cor) { this.cor = cor; }
    public Boolean getAtivo() { return ativo; }
    public void setAtivo(Boolean ativo) { this.ativo = ativo; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
}
