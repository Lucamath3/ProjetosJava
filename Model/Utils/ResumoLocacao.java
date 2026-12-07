package br.uema.locadora.Model.Utils;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

import br.uema.locadora.Enums.SituacaoLocacao;

/** Dados das locações necessários para consultas e relatórios. */
public class ResumoLocacao {
    public final UUID id;
    public final UUID cliente;
    public final UUID funcionario;
    public final UUID veiculo;
    public final LocalDate retirada;
    public final LocalDate devolucaoPrevista;
    public final LocalDate devolucaoReal;
    public final SituacaoLocacao situacao;
    public final BigDecimal valorPrevisto;
    public final BigDecimal valorFinal;
    public final BigDecimal tarifaContratada;

    public ResumoLocacao(UUID id, UUID cliente, UUID funcionario, UUID veiculo, LocalDate retirada,
            LocalDate devolucaoPrevista, LocalDate devolucaoReal, SituacaoLocacao situacao,
            BigDecimal valorPrevisto, BigDecimal valorFinal, BigDecimal tarifaContratada) {
        this.id = id; this.cliente = cliente; this.funcionario = funcionario; this.veiculo = veiculo;
        this.retirada = retirada; this.devolucaoPrevista = devolucaoPrevista; this.devolucaoReal = devolucaoReal;
        this.situacao = situacao; this.valorPrevisto = valorPrevisto; this.valorFinal = valorFinal;
        this.tarifaContratada = tarifaContratada;
    }
}
