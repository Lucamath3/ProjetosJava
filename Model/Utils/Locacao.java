package Locadora.br.uema.locadora.Model.Utils;

import java.io.Serializable;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import Locadora.br.uema.locadora.Enums.Situacao;
import Locadora.br.uema.locadora.Enums.SituacaoLocacao;
import Locadora.br.uema.locadora.Model.Pessoa.Cliente;
import Locadora.br.uema.locadora.Model.Pessoa.Funcionario;
import Locadora.br.uema.locadora.Model.Veiculo.Veiculo;


public class Locacao implements Serializable {

    private final UUID idLocacao;
    private Cliente cliente;
    private Veiculo veiculo;
    private Funcionario funcionario;

    private LocalDate dataRetirada;
    private LocalDate dataDevolucaoPrevista;
    private LocalDate dataDevolucaoReal;

    private double valorTotal;
    private SituacaoLocacao situacao;

    public Locacao() {
        this.idLocacao = UUID.randomUUID();
        this.situacao = SituacaoLocacao.ATIVA;
    }

    public Locacao(Cliente cliente, Veiculo veiculo, Funcionario funcionario,
                   LocalDate dataRetirada, LocalDate dataDevolucaoPrevista) {
        if (!veiculo.getDisponibilidade()) {
            throw new IllegalStateException("O veículo selecionado não está disponível para locação.");
        }
        if (dataDevolucaoPrevista.isBefore(dataRetirada)) {
            throw new IllegalArgumentException("A data prevista de devolução não pode ser anterior à retirada.");
        }

        this.idLocacao = UUID.randomUUID();
        this.cliente = cliente;
        this.veiculo = veiculo;
        this.funcionario = funcionario;
        this.dataRetirada = dataRetirada;
        this.dataDevolucaoPrevista = dataDevolucaoPrevista;
        this.situacao = SituacaoLocacao.ATIVA;

        // Atualiza status do veículo e calcula o valor inicial previsto
        this.veiculo.setAlterarSituacao(Situacao.ALUGADO);
        this.valorTotal = calcularValorPrevisto();
    }

    // --- Regras de Negócio ---

    public int calcularDiasPrevistos() {
        long dias = ChronoUnit.DAYS.between(dataRetirada, dataDevolucaoPrevista);
        return (int) Math.max(1, dias); // Garante cobrança mínima de 1 diária
    }

    public double calcularValorPrevisto() {
        return veiculo.calcularValorLocacao(calcularDiasPrevistos());
    }

    public double finalizarLocacao(LocalDate dataDevolucaoReal, double novaQuilometragem) {
        if (this.situacao != SituacaoLocacao.ATIVA) {
            throw new IllegalStateException("Esta locação já foi encerrada ou cancelada.");
        }
        if (dataDevolucaoReal.isBefore(dataRetirada)) {
            throw new IllegalArgumentException("A data de devolução não pode ser anterior à retirada.");
        }

        this.dataDevolucaoReal = dataDevolucaoReal;

        // Calcula dias efetivos de uso
        long diasReais = Math.max(1, ChronoUnit.DAYS.between(dataRetirada, dataDevolucaoReal));
        double valorBase = veiculo.calcularValorLocacao((int) diasReais);

        // Aplica multa de 20% sobre as diárias excedentes em caso de atraso
        double multaAtraso = 0.0;
        if (dataDevolucaoReal.isAfter(dataDevolucaoPrevista)) {
            long diasAtraso = ChronoUnit.DAYS.between(dataDevolucaoPrevista, dataDevolucaoReal);
            multaAtraso = (diasAtraso * veiculo.getValorDiaria()) * 0.20;
        }

        this.valorTotal = valorBase + multaAtraso;
        this.situacao = SituacaoLocacao.FINALIZADA;

        // Atualiza quilometragem e libera o veículo novamente
        this.veiculo.setAtualizarQuilometragem(novaQuilometragem);
        this.veiculo.setAlterarSituacao(Situacao.DISPONIVEL);

        return this.valorTotal;
    }

    public void cancelarLocacao() {
        if (this.situacao != SituacaoLocacao.ATIVA) {
            throw new IllegalStateException("Apenas locações ativas podem ser canceladas.");
        }
        this.situacao = SituacaoLocacao.CANCELADA;
        this.veiculo.setAlterarSituacao(Situacao.DISPONIVEL);
    }

    // --- Getters e Setters ---

    public UUID getIdLocacao() {
        return idLocacao;
    }

    public Cliente getCliente() {
        return cliente;
    }

    public void setCliente(Cliente cliente) {
        this.cliente = cliente;
    }

    public Veiculo getVeiculo() {
        return veiculo;
    }

    public void setVeiculo(Veiculo veiculo) {
        this.veiculo = veiculo;
    }

    public Funcionario getFuncionario() {
        return funcionario;
    }

    public void setFuncionario(Funcionario funcionario) {
        this.funcionario = funcionario;
    }

    public LocalDate getDataRetirada() {
        return dataRetirada;
    }

    public void setDataRetirada(LocalDate dataRetirada) {
        this.dataRetirada = dataRetirada;
    }

    public LocalDate getDataDevolucaoPrevista() {
        return dataDevolucaoPrevista;
    }

    public void setDataDevolucaoPrevista(LocalDate dataDevolucaoPrevista) {
        this.dataDevolucaoPrevista = dataDevolucaoPrevista;
    }

    public LocalDate getDataDevolucaoReal() {
        return dataDevolucaoReal;
    }

    public double getValorTotal() {
        return valorTotal;
    }

    public SituacaoLocacao getSituacao() {
        return situacao;
    }
}