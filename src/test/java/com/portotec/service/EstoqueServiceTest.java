package com.portotec.service;

import com.portotec.exception.RegraDeNegocioException;
import com.portotec.model.EstoqueItem;
import com.portotec.model.EstoqueMovimento;
import com.portotec.repository.EstoqueItemRepository;
import com.portotec.repository.EstoqueMovimentoRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Testes do custo medio ponderado.
 *
 * Esta e a regra mais cara de errar no sistema: custo medio errado
 * contamina margem, precificacao e o fechamento do mes inteiro, e o erro
 * so aparece quando alguem confere o inventario.
 */
@ExtendWith(MockitoExtension.class)
class EstoqueServiceTest {

    @Mock EstoqueItemRepository itens;
    @Mock EstoqueMovimentoRepository movimentos;
    @InjectMocks EstoqueService service;

    EstoqueItem peca;

    @BeforeEach
    void preparar() {
        peca = new EstoqueItem();
        peca.setId(1L);
        peca.setCodigo("PLACA-001");
        peca.setSaldo(BigDecimal.ZERO);
        peca.setCustoMedio(BigDecimal.ZERO);
        peca.setEstoqueMinimo(new BigDecimal("2"));
    }

    @Test
    @DisplayName("primeira entrada define o custo medio como o custo pago")
    void primeiraEntrada() {
        when(itens.findByCodigoIgnoreCase("PLACA-001")).thenReturn(Optional.of(peca));

        service.darEntrada("PLACA-001", new BigDecimal("10"), new BigDecimal("100"), "compra", "NF-1");

        assertThat(peca.getSaldo()).isEqualByComparingTo("10");
        assertThat(peca.getCustoMedio()).isEqualByComparingTo("100");
    }

    @Test
    @DisplayName("segunda entrada com preco diferente pondera pelas quantidades")
    void mediaPonderada() {
        when(itens.findByCodigoIgnoreCase("PLACA-001")).thenReturn(Optional.of(peca));

        // 10 pecas a 100 = 1000
        service.darEntrada("PLACA-001", new BigDecimal("10"), new BigDecimal("100"), "compra", "NF-1");
        // mais 10 a 200 = 2000  ->  3000 / 20 unidades = 150
        service.darEntrada("PLACA-001", new BigDecimal("10"), new BigDecimal("200"), "compra", "NF-2");

        assertThat(peca.getSaldo()).isEqualByComparingTo("20");
        assertThat(peca.getCustoMedio()).isEqualByComparingTo("150");
    }

    @Test
    @DisplayName("quantidades desiguais puxam a media para o lote maior")
    void mediaPonderadaDesigual() {
        when(itens.findByCodigoIgnoreCase("PLACA-001")).thenReturn(Optional.of(peca));

        // 30 a 10 = 300 ; mais 10 a 50 = 500  ->  800 / 40 = 20
        service.darEntrada("PLACA-001", new BigDecimal("30"), new BigDecimal("10"), "compra", null);
        service.darEntrada("PLACA-001", new BigDecimal("10"), new BigDecimal("50"), "compra", null);

        assertThat(peca.getCustoMedio()).isEqualByComparingTo("20");
    }

    @Test
    @DisplayName("saida reduz o saldo e nao mexe no custo medio")
    void saidaNaoAlteraCusto() {
        when(itens.findByCodigoIgnoreCase("PLACA-001")).thenReturn(Optional.of(peca));
        service.darEntrada("PLACA-001", new BigDecimal("10"), new BigDecimal("100"), "compra", null);

        service.darSaida("PLACA-001", new BigDecimal("4"), "os", "OS-77");

        assertThat(peca.getSaldo()).isEqualByComparingTo("6");
        assertThat(peca.getCustoMedio()).isEqualByComparingTo("100");
    }

    @Test
    @DisplayName("saida maior que o saldo e recusada")
    void saidaAcimaDoSaldo() {
        when(itens.findByCodigoIgnoreCase("PLACA-001")).thenReturn(Optional.of(peca));
        service.darEntrada("PLACA-001", new BigDecimal("3"), new BigDecimal("100"), "compra", null);

        assertThatThrownBy(() ->
                service.darSaida("PLACA-001", new BigDecimal("5"), "os", "OS-78"))
                .isInstanceOf(RegraDeNegocioException.class)
                .hasMessageContaining("Saldo insuficiente");

        assertThat(peca.getSaldo()).isEqualByComparingTo("3");
    }

    @Test
    @DisplayName("quantidade zero ou negativa e recusada na entrada")
    void entradaInvalida() {
        assertThatThrownBy(() ->
                service.darEntrada("PLACA-001", BigDecimal.ZERO, new BigDecimal("10"), null, null))
                .isInstanceOf(RegraDeNegocioException.class);

        assertThatThrownBy(() ->
                service.darEntrada("PLACA-001", new BigDecimal("-1"), new BigDecimal("10"), null, null))
                .isInstanceOf(RegraDeNegocioException.class);

        verifyNoInteractions(movimentos);
    }

    @Test
    @DisplayName("todo movimento grava o saldo resultante para auditoria")
    void movimentoGuardaSaldoApos() {
        when(itens.findByCodigoIgnoreCase("PLACA-001")).thenReturn(Optional.of(peca));

        service.darEntrada("PLACA-001", new BigDecimal("7"), new BigDecimal("30"), "compra", "NF-9");

        ArgumentCaptor<EstoqueMovimento> capturado = ArgumentCaptor.forClass(EstoqueMovimento.class);
        verify(movimentos).save(capturado.capture());

        EstoqueMovimento m = capturado.getValue();
        assertThat(m.getTipo()).isEqualTo(EstoqueMovimento.Tipo.ENTRADA);
        assertThat(m.getQuantidade()).isEqualByComparingTo("7");
        assertThat(m.getSaldoApos()).isEqualByComparingTo("7");
        assertThat(m.getReferencia()).isEqualTo("NF-9");
    }

    @Test
    @DisplayName("ajuste de inventario registra apenas a diferenca contada")
    void ajusteRegistraDiferenca() {
        when(itens.findByCodigoIgnoreCase("PLACA-001")).thenReturn(Optional.of(peca));
        service.darEntrada("PLACA-001", new BigDecimal("10"), new BigDecimal("100"), "compra", null);
        reset(movimentos);

        // prateleira tinha 8, sistema dizia 10
        service.ajustar("PLACA-001", new BigDecimal("8"), "contagem de dezembro");

        ArgumentCaptor<EstoqueMovimento> capturado = ArgumentCaptor.forClass(EstoqueMovimento.class);
        verify(movimentos).save(capturado.capture());

        assertThat(peca.getSaldo()).isEqualByComparingTo("8");
        assertThat(capturado.getValue().getQuantidade()).isEqualByComparingTo("-2");
        assertThat(capturado.getValue().getTipo()).isEqualTo(EstoqueMovimento.Tipo.AJUSTE);
    }

    @Test
    @DisplayName("ajuste que bate com o sistema nao gera movimento")
    void ajusteSemDiferenca() {
        when(itens.findByCodigoIgnoreCase("PLACA-001")).thenReturn(Optional.of(peca));
        service.darEntrada("PLACA-001", new BigDecimal("5"), new BigDecimal("10"), "compra", null);
        reset(movimentos);

        service.ajustar("PLACA-001", new BigDecimal("5"), "contagem");

        verify(movimentos, never()).save(any());
    }

    @Test
    @DisplayName("item abaixo do minimo e sinalizado")
    void abaixoDoMinimo() {
        when(itens.findByCodigoIgnoreCase("PLACA-001")).thenReturn(Optional.of(peca));
        service.darEntrada("PLACA-001", new BigDecimal("1"), new BigDecimal("10"), "compra", null);

        assertThat(peca.isAbaixoDoMinimo()).isTrue();
    }
}
