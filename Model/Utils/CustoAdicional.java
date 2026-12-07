package br.uema.locadora.Model.Utils;

import java.math.BigDecimal;
import java.util.Objects;

public class CustoAdicional {
    private final String descricao;
    private final BigDecimal valor;

    public CustoAdicional(String descricao, BigDecimal valor) {
        if (descricao == null || descricao.isBlank()) throw new IllegalArgumentException("Informe a descrição da despesa.");
        this.descricao = descricao.trim();
        this.valor = Objects.requireNonNull(valor, "Informe o valor da despesa.");
        if (valor.signum() <= 0 || valor.scale() > 2)
            throw new IllegalArgumentException("O valor da despesa deve ser positivo e ter até duas casas decimais.");
    }

    public String getDescricao() { return descricao; }
    public BigDecimal getValor() { return valor; }
}
