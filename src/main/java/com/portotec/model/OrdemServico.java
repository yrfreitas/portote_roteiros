package com.portotec.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.PositiveOrZero;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

/**
 * Ordem de servico: o registro central da operacao.
 *
 * Um equipamento entra, e diagnosticado, orcado, aprovado ou nao, reparado
 * e devolvido. Cada etapa e um estado (ver StatusOrdemServico).
 */
@Entity
@Table(name = "ordens_servico")
public class OrdemServico {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /* LAZY de proposito: listar ordens nao deve arrastar o cliente inteiro
       em cada linha. Quem precisa do cliente pede explicitamente. */
    @NotNull(message = "Ordem de servico precisa de um cliente")
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "cliente_id", nullable = false)
    private Cliente cliente;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "tecnico_id")
    private Tecnico tecnico;

    @Size(max = 120)
    private String atendente;

    @Size(max = 80)
    @Column(name = "tipo_aparelho")
    private String tipoAparelho;

    @Size(max = 80)
    private String marca;

    @Size(max = 80)
    private String modelo;

    @Size(max = 80)
    @Column(name = "numero_serie")
    private String numeroSerie;

    @Size(max = 255)
    private String acessorios;

    @Column(name = "defeito_declarado", columnDefinition = "TEXT")
    private String defeitoDeclarado;

    /* BigDecimal, nunca double: valor em ponto flutuante acumula erro de
       arredondamento, e aqui o numero vira fatura. */
    @PositiveOrZero(message = "Taxa de avaliacao nao pode ser negativa")
    @Column(name = "taxa_avaliacao", nullable = false, precision = 12, scale = 2)
    private BigDecimal taxaAvaliacao = BigDecimal.ZERO;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false, length = 30)
    private StatusOrdemServico status = StatusOrdemServico.ABERTA;

    @Column(columnDefinition = "TEXT")
    private String observacao;

    /* orphanRemoval: item retirado da lista some do banco. Sem isso sobram
       linhas orfas em ordem_servico_itens. */
    /* Fora do JSON da ordem: na listagem a colecao nao e carregada, e
       tentar serializa-la estoura com a sessao ja fechada. Os itens tem
       recurso proprio: GET /api/ordens/{id}/itens. */
    @JsonIgnore
    @OneToMany(mappedBy = "ordemServico", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<OrdemServicoItem> itens = new ArrayList<>();

    @Column(name = "criado_em", nullable = false, updatable = false)
    private LocalDateTime criadoEm;

    @Column(name = "atualizado_em")
    private LocalDateTime atualizadoEm;

    @Column(name = "encerrado_em")
    private LocalDateTime encerradoEm;

    @PrePersist
    void aoCriar() {
        criadoEm = LocalDateTime.now();
    }

    @PreUpdate
    void aoAtualizar() {
        atualizadoEm = LocalDateTime.now();
    }

    /** Total da ordem: soma dos itens mais a taxa de avaliacao.
     *
     *  Fora do JSON: Jackson chamaria este metodo ao serializar a ordem,
     *  e percorrer os itens dispararia o carregamento da colecao LAZY com
     *  a sessao ja fechada. O total e exposto em /api/ordens/{id}/total e
     *  em /api/ordens/{id}/resumo, que rodam dentro da transacao. */
    @JsonIgnore
    public BigDecimal getTotal() {
        return itens.stream()
                .map(OrdemServicoItem::getSubtotal)
                .reduce(BigDecimal.ZERO, BigDecimal::add)
                .add(taxaAvaliacao == null ? BigDecimal.ZERO : taxaAvaliacao);
    }

    /* Metodos dos dois lados da relacao: manter a lista e o campo
       item.ordemServico em sincronia evita o classico item salvo sem pai. */
    public void adicionarItem(OrdemServicoItem item) {
        itens.add(item);
        item.setOrdemServico(this);
    }

    public void removerItem(OrdemServicoItem item) {
        itens.remove(item);
        item.setOrdemServico(null);
    }

    public Long getId() { return id; }
    public void setId(Long id) { this.id = id; }
    public Cliente getCliente() { return cliente; }
    public void setCliente(Cliente cliente) { this.cliente = cliente; }
    public Tecnico getTecnico() { return tecnico; }
    public void setTecnico(Tecnico tecnico) { this.tecnico = tecnico; }
    public String getAtendente() { return atendente; }
    public void setAtendente(String atendente) { this.atendente = atendente; }
    public String getTipoAparelho() { return tipoAparelho; }
    public void setTipoAparelho(String tipoAparelho) { this.tipoAparelho = tipoAparelho; }
    public String getMarca() { return marca; }
    public void setMarca(String marca) { this.marca = marca; }
    public String getModelo() { return modelo; }
    public void setModelo(String modelo) { this.modelo = modelo; }
    public String getNumeroSerie() { return numeroSerie; }
    public void setNumeroSerie(String numeroSerie) { this.numeroSerie = numeroSerie; }
    public String getAcessorios() { return acessorios; }
    public void setAcessorios(String acessorios) { this.acessorios = acessorios; }
    public String getDefeitoDeclarado() { return defeitoDeclarado; }
    public void setDefeitoDeclarado(String defeitoDeclarado) { this.defeitoDeclarado = defeitoDeclarado; }
    public BigDecimal getTaxaAvaliacao() { return taxaAvaliacao; }
    public void setTaxaAvaliacao(BigDecimal taxaAvaliacao) { this.taxaAvaliacao = taxaAvaliacao; }
    public StatusOrdemServico getStatus() { return status; }
    public void setStatus(StatusOrdemServico status) { this.status = status; }
    public String getObservacao() { return observacao; }
    public void setObservacao(String observacao) { this.observacao = observacao; }
    public List<OrdemServicoItem> getItens() { return itens; }
    public LocalDateTime getCriadoEm() { return criadoEm; }
    public LocalDateTime getAtualizadoEm() { return atualizadoEm; }
    public LocalDateTime getEncerradoEm() { return encerradoEm; }
    public void setEncerradoEm(LocalDateTime encerradoEm) { this.encerradoEm = encerradoEm; }
}
