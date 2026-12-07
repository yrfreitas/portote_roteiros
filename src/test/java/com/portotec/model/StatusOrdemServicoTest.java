package com.portotec.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes da maquina de estados da ordem de servico.
 *
 * O que estes testes protegem: que ninguem consiga pular etapa. No sistema
 * anterior era possivel marcar uma ordem como entregue sem ter passado pelo
 * reparo, e isso virava equipamento saindo da loja sem registro do servico.
 */
class StatusOrdemServicoTest {

    @Test
    @DisplayName("fluxo feliz completo e permitido etapa por etapa")
    void fluxoCompleto() {
        assertThat(StatusOrdemServico.ABERTA.podeIrPara(StatusOrdemServico.EM_ANALISE)).isTrue();
        assertThat(StatusOrdemServico.EM_ANALISE.podeIrPara(StatusOrdemServico.AGUARDANDO_APROVACAO)).isTrue();
        assertThat(StatusOrdemServico.AGUARDANDO_APROVACAO.podeIrPara(StatusOrdemServico.APROVADA)).isTrue();
        assertThat(StatusOrdemServico.APROVADA.podeIrPara(StatusOrdemServico.EM_REPARO)).isTrue();
        assertThat(StatusOrdemServico.EM_REPARO.podeIrPara(StatusOrdemServico.PRONTA)).isTrue();
        assertThat(StatusOrdemServico.PRONTA.podeIrPara(StatusOrdemServico.ENTREGUE)).isTrue();
    }

    @Test
    @DisplayName("nao se entrega uma ordem recem-aberta")
    void naoPulaEtapa() {
        assertThat(StatusOrdemServico.ABERTA.podeIrPara(StatusOrdemServico.ENTREGUE)).isFalse();
        assertThat(StatusOrdemServico.ABERTA.podeIrPara(StatusOrdemServico.PRONTA)).isFalse();
        assertThat(StatusOrdemServico.EM_ANALISE.podeIrPara(StatusOrdemServico.EM_REPARO)).isFalse();
    }

    @Test
    @DisplayName("orcamento reprovado devolve o aparelho, nao vai para reparo")
    void reprovadaSoEntrega() {
        assertThat(StatusOrdemServico.REPROVADA.podeIrPara(StatusOrdemServico.ENTREGUE)).isTrue();
        assertThat(StatusOrdemServico.REPROVADA.podeIrPara(StatusOrdemServico.EM_REPARO)).isFalse();
    }

    @Test
    @DisplayName("estado final nao tem saida")
    void estadoFinalEhTerminal() {
        assertThat(StatusOrdemServico.ENTREGUE.ehFinal()).isTrue();
        assertThat(StatusOrdemServico.CANCELADA.ehFinal()).isTrue();
        assertThat(StatusOrdemServico.ENTREGUE.proximosPossiveis()).isEmpty();
        assertThat(StatusOrdemServico.CANCELADA.proximosPossiveis()).isEmpty();
    }

    @Test
    @DisplayName("ordem entregue nao volta atras")
    void entregueNaoRetrocede() {
        for (StatusOrdemServico destino : StatusOrdemServico.values()) {
            assertThat(StatusOrdemServico.ENTREGUE.podeIrPara(destino))
                    .as("ENTREGUE nao deveria ir para %s", destino)
                    .isFalse();
        }
    }

    @ParameterizedTest
    @EnumSource(value = StatusOrdemServico.class,
                names = {"ABERTA", "EM_ANALISE", "AGUARDANDO_APROVACAO", "APROVADA", "EM_REPARO"})
    @DisplayName("ordem em andamento sempre pode ser cancelada")
    void andamentoPodeCancelar(StatusOrdemServico estado) {
        assertThat(estado.podeIrPara(StatusOrdemServico.CANCELADA)).isTrue();
    }

    @Test
    @DisplayName("ordem pronta nao pode mais ser cancelada, so entregue")
    void prontaSoEntrega() {
        assertThat(StatusOrdemServico.PRONTA.proximosPossiveis())
                .containsExactly(StatusOrdemServico.ENTREGUE);
    }
}
