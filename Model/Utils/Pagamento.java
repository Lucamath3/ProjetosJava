package br.uema.locadora.Model.Utils;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.Objects;
import java.util.UUID;

public class Pagamento implements Serializable {
    private final UUID idPagamento;
    private Locacao locacao;
    private LocalDate dataPagamento;
    private double valor;
    private String formaPagamento;

    public Pagamento() {
        this.idPagamento = UUID.randomUUID();
    }

    public Pagamento(Locacao locacao, LocalDate dataPagamento, double valor, String formaPagamento) {
        this();
        this.locacao = Objects.requireNonNull(locacao, "A locação é obrigatória.");
        this.dataPagamento = Objects.requireNonNull(dataPagamento, "A data do pagamento é obrigatória.");
        setValor(valor);
        this.formaPagamento = Objects.requireNonNull(formaPagamento, "A forma de pagamento é obrigatória.");
    }

    public UUID getIdPagamento() {
        return idPagamento;
    }

    public Locacao getLocacao() {
        return locacao;
    }

    public void setLocacao(Locacao locacao) {
        this.locacao = locacao;
    }

    public LocalDate getDataPagamento() {
        return dataPagamento;
    }

    public void setDataPagamento(LocalDate dataPagamento) {
        this.dataPagamento = dataPagamento;
    }

    public double getValor() {
        return valor;
    }

    public void setValor(double valor) {
        if (!Double.isFinite(valor) || valor < 0) {
            throw new IllegalArgumentException("O valor do pagamento deve ser finito e não negativo.");
        }
        this.valor = valor;
    }

    public String getFormaPagamento() {
        return formaPagamento;
    }

    public void setFormaPagamento(String formaPagamento) {
        this.formaPagamento = formaPagamento;
    }
}
