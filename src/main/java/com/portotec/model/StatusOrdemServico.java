package com.portotec.model;

import java.util.Collections;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;

/**
 * Estados de uma ordem de servico e as transicoes permitidas entre eles.
 *
 * A maquina de estados fica aqui, e nao espalhada em condicionais pelos
 * servicos, por um motivo pratico: no sistema anterior a regra vivia em
 * varios pontos e divergia entre a tela do balcao e a do tecnico.
 * Centralizada, existe uma unica resposta para "essa mudanca pode".
 */
public enum StatusOrdemServico {

    ABERTA,
    EM_ANALISE,
    AGUARDANDO_APROVACAO,
    APROVADA,
    REPROVADA,
    EM_REPARO,
    PRONTA,
    ENTREGUE,
    CANCELADA;

    private static final Map<StatusOrdemServico, Set<StatusOrdemServico>> PERMITIDAS = Map.of(
            ABERTA,               EnumSet.of(EM_ANALISE, CANCELADA),
            EM_ANALISE,           EnumSet.of(AGUARDANDO_APROVACAO, CANCELADA),
            AGUARDANDO_APROVACAO, EnumSet.of(APROVADA, REPROVADA, CANCELADA),
            APROVADA,             EnumSet.of(EM_REPARO, CANCELADA),
            REPROVADA,            EnumSet.of(ENTREGUE, CANCELADA),
            EM_REPARO,            EnumSet.of(PRONTA, CANCELADA),
            PRONTA,               EnumSet.of(ENTREGUE),
            ENTREGUE,             EnumSet.noneOf(StatusOrdemServico.class),
            CANCELADA,            EnumSet.noneOf(StatusOrdemServico.class)
    );

    /** Estados finais: a ordem saiu do fluxo e nao muda mais. */
    public boolean ehFinal() {
        return this == ENTREGUE || this == CANCELADA;
    }

    public boolean podeIrPara(StatusOrdemServico destino) {
        return PERMITIDAS.getOrDefault(this, Collections.emptySet()).contains(destino);
    }

    public Set<StatusOrdemServico> proximosPossiveis() {
        return Collections.unmodifiableSet(PERMITIDAS.getOrDefault(this, Collections.emptySet()));
    }
}
