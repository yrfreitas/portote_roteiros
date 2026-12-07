package com.portotec.service;

import com.portotec.exception.RecursoNaoEncontradoException;
import com.portotec.exception.RegraDeNegocioException;
import com.portotec.model.EstoqueItem;
import com.portotec.model.EstoqueMovimento;
import com.portotec.repository.EstoqueItemRepository;
import com.portotec.repository.EstoqueMovimentoRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;

/**
 * Regras de estoque: entrada, saida e custo medio ponderado.
 *
 * Toda alteracao de saldo passa por aqui e sempre gera um movimento. Nenhum
 * outro ponto do sistema escreve em saldo ou custo_medio direto, porque foi
 * exatamente assim que o estoque divergiu no sistema anterior: duas telas
 * mexendo no numero por caminhos diferentes.
 */
@Service
public class EstoqueService {

    /* Casas decimais do custo. Quatro, e nao duas, porque custo medio e
       divisao: arredondar a cada entrada faz o erro crescer com o tempo. */
    private static final int ESCALA_CUSTO = 4;

    private final EstoqueItemRepository itens;
    private final EstoqueMovimentoRepository movimentos;

    public EstoqueService(EstoqueItemRepository itens, EstoqueMovimentoRepository movimentos) {
        this.itens = itens;
        this.movimentos = movimentos;
    }

    @Transactional(readOnly = true)
    public List<EstoqueItem> listar() {
        return itens.findAll();
    }

    @Transactional(readOnly = true)
    public EstoqueItem buscarPorId(Long id) {
        return itens.findById(id)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Item de estoque", id));
    }

    @Transactional(readOnly = true)
    public EstoqueItem buscarPorCodigo(String codigo) {
        return itens.findByCodigoIgnoreCase(codigo)
                .orElseThrow(() -> new RecursoNaoEncontradoException("Item de estoque", codigo));
    }

    @Transactional(readOnly = true)
    public List<EstoqueItem> abaixoDoMinimo() {
        return itens.buscarAbaixoDoMinimo();
    }

    @Transactional
    public EstoqueItem cadastrar(EstoqueItem item) {
        if (itens.existsByCodigoIgnoreCase(item.getCodigo())) {
            throw new RegraDeNegocioException("Ja existe peca com o codigo " + item.getCodigo());
        }
        /* Cadastro nasce zerado. Se a peca ja chegou com quantidade, isso e
           uma ENTRADA e tem de virar movimento, nao saldo inicial solto. */
        item.setSaldo(BigDecimal.ZERO);
        item.setCustoMedio(BigDecimal.ZERO);
        return itens.save(item);
    }

    /**
     * Entrada de mercadoria, recalculando o custo medio ponderado.
     *
     * <pre>
     * custoNovo = (saldoAntigo * custoAntigo + quantidade * custoUnitario)
     *             / (saldoAntigo + quantidade)
     * </pre>
     *
     * E a mesma formula do sistema anterior. O ponto da media ponderada e
     * que o custo de cada unidade em estoque passa a refletir o que foi
     * efetivamente pago pelo lote inteiro, e nao apenas pela ultima compra.
     */
    @Transactional
    public EstoqueItem darEntrada(String codigo, BigDecimal quantidade, BigDecimal custoUnitario,
                                  String origem, String referencia) {

        exigirPositivo(quantidade, "Quantidade de entrada deve ser maior que zero");
        if (custoUnitario == null || custoUnitario.signum() < 0) {
            throw new RegraDeNegocioException("Custo unitario nao pode ser negativo");
        }

        EstoqueItem item = buscarPorCodigo(codigo);

        BigDecimal saldoAntigo = item.getSaldo();
        BigDecimal custoAntigo = item.getCustoMedio();
        BigDecimal saldoNovo = saldoAntigo.add(quantidade);

        BigDecimal valorEstoque = saldoAntigo.multiply(custoAntigo);
        BigDecimal valorEntrada = quantidade.multiply(custoUnitario);
        BigDecimal custoNovo = valorEstoque.add(valorEntrada)
                .divide(saldoNovo, ESCALA_CUSTO, RoundingMode.HALF_UP);

        item.setSaldo(saldoNovo);
        item.setCustoMedio(custoNovo);
        itens.save(item);

        registrar(item, EstoqueMovimento.Tipo.ENTRADA, quantidade, saldoNovo,
                  custoUnitario, origem, referencia, null);
        return item;
    }

    /**
     * Saida de mercadoria.
     *
     * O custo medio NAO muda na saida: tirar peca do estoque nao altera
     * quanto as que ficaram custaram. Muda so o saldo.
     */
    @Transactional
    public EstoqueItem darSaida(String codigo, BigDecimal quantidade,
                                String origem, String referencia) {

        exigirPositivo(quantidade, "Quantidade de saida deve ser maior que zero");

        EstoqueItem item = buscarPorCodigo(codigo);

        /* Saldo negativo e recusado: no balcao isso significa vender peca
           que nao existe, e o erro so aparece no inventario, meses depois. */
        if (item.getSaldo().compareTo(quantidade) < 0) {
            throw new RegraDeNegocioException(
                    "Saldo insuficiente para " + item.getCodigo()
                    + ": disponivel " + item.getSaldo() + ", pedido " + quantidade);
        }

        BigDecimal saldoNovo = item.getSaldo().subtract(quantidade);
        item.setSaldo(saldoNovo);
        itens.save(item);

        registrar(item, EstoqueMovimento.Tipo.SAIDA, quantidade, saldoNovo,
                  item.getCustoMedio(), origem, referencia, null);
        return item;
    }

    /**
     * Ajuste de inventario: corrige o saldo para o valor contado na
     * prateleira, registrando a diferenca como movimento.
     */
    @Transactional
    public EstoqueItem ajustar(String codigo, BigDecimal saldoContado, String observacao) {
        if (saldoContado == null || saldoContado.signum() < 0) {
            throw new RegraDeNegocioException("Saldo contado nao pode ser negativo");
        }

        EstoqueItem item = buscarPorCodigo(codigo);
        BigDecimal diferenca = saldoContado.subtract(item.getSaldo());

        if (diferenca.signum() == 0) {
            return item;
        }

        item.setSaldo(saldoContado);
        itens.save(item);

        registrar(item, EstoqueMovimento.Tipo.AJUSTE, diferenca, saldoContado,
                  item.getCustoMedio(), "inventario", null, observacao);
        return item;
    }

    private void exigirPositivo(BigDecimal valor, String mensagem) {
        if (valor == null || valor.signum() <= 0) {
            throw new RegraDeNegocioException(mensagem);
        }
    }

    private void registrar(EstoqueItem item, EstoqueMovimento.Tipo tipo, BigDecimal quantidade,
                           BigDecimal saldoApos, BigDecimal custoUnitario,
                           String origem, String referencia, String observacao) {
        EstoqueMovimento m = new EstoqueMovimento();
        m.setItem(item);
        m.setTipo(tipo);
        m.setQuantidade(quantidade);
        m.setSaldoApos(saldoApos);
        m.setCustoUnitario(custoUnitario);
        m.setOrigem(origem);
        m.setReferencia(referencia);
        m.setObservacao(observacao);
        movimentos.save(m);
    }
}
