package br.uema.locadora.Model.Utils;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

import br.uema.locadora.Enums.FormaPagamento;
import br.uema.locadora.Enums.SituacaoPagamento;

/** Representa o pagamento associado a uma locação. */
public class Pagamento implements Serializable {
    private final UUID idPagamento;
    private final UUID idLocacao;
    private final Locacao locacao;
    private final BigDecimal valor;
    private final FormaPagamento formaPagamento;
    private LocalDate dataPagamento;
    private SituacaoPagamento situacao;

    public Pagamento(UUID idLocacao, BigDecimal valor, FormaPagamento formaPagamento) {
        this(UUID.randomUUID(), idLocacao, null, valor, formaPagamento, null, SituacaoPagamento.PENDENTE);
    }

    public Pagamento(Locacao locacao, BigDecimal valor, FormaPagamento formaPagamento) {
        this(UUID.randomUUID(), Objects.requireNonNull(locacao).getIdLocacao(), locacao, valor,
                formaPagamento, null, SituacaoPagamento.PENDENTE);
    }

    public Pagamento(UUID idPagamento, UUID idLocacao, BigDecimal valor, FormaPagamento formaPagamento,
            LocalDate dataPagamento, SituacaoPagamento situacao) {
        this(idPagamento, idLocacao, null, valor, formaPagamento, dataPagamento, situacao);
    }

    private Pagamento(UUID idPagamento, UUID idLocacao, Locacao locacao, BigDecimal valor,
            FormaPagamento formaPagamento, LocalDate dataPagamento, SituacaoPagamento situacao) {
        this.idPagamento = Objects.requireNonNull(idPagamento);
        this.idLocacao = Objects.requireNonNull(idLocacao);
        this.locacao = locacao;
        this.valor = Objects.requireNonNull(valor);
        if (valor.signum() < 0 || valor.scale() > 2) {
            throw new IllegalArgumentException("Valor de pagamento inválido.");
        }
        this.formaPagamento = Objects.requireNonNull(formaPagamento);
        this.situacao = Objects.requireNonNull(situacao);
        if ((situacao == SituacaoPagamento.QUITADO) != (dataPagamento != null))
            throw new IllegalArgumentException("Data incompatível com a situação do pagamento.");
        this.dataPagamento = dataPagamento;
    }

    public UUID getIdPagamento() { return idPagamento; }
    public UUID getIdLocacao() { return idLocacao; }
    public Locacao getLocacao() { return locacao; }
    public BigDecimal getValor() { return valor; }
    public FormaPagamento getFormaPagamento() { return formaPagamento; }
    public LocalDate getDataPagamento() { return dataPagamento; }
    public SituacaoPagamento getSituacao() { return situacao; }

    public void quitar(LocalDate data) {
        if (situacao == SituacaoPagamento.QUITADO) {
            throw new IllegalStateException("O pagamento já está quitado.");
        }
        dataPagamento = Objects.requireNonNull(data, "A data do pagamento é obrigatória.");
        situacao = SituacaoPagamento.QUITADO;
    }
}
