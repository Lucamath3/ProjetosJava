package br.uema.locadora.Model.Veiculo;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

import br.uema.locadora.Enums.Situacao;
import br.uema.locadora.Enums.SituacaoLocacao;
import br.uema.locadora.Interfaces.Locavel;

/** Representa um veículo da frota e seu estado de locação. */
public abstract class Veiculo implements Serializable, Locavel{
    
    private final UUID idVeiculo;
    private String placa;
    private String marca;
    private String modelo;
    private String ano;
    private double quilometragem;
    private Double valorDiaria;
    private Situacao situacaoVeiculo;
    private SituacaoLocacao situacaoLocacaoVeiculo;

    // Construtor da classe Veículo

    public Veiculo(String placa, String marca, String modelo, String ano,
                   double quilometragem, Double valorDiaria, 
                   Situacao situacaoVeiculo, SituacaoLocacao situacaoLocacao){
        this.idVeiculo = UUID.randomUUID();
        this.placa = placa;
        this.marca = marca;
        this.modelo = modelo;
        this.ano = ano;
        this.quilometragem = quilometragem;
        this.valorDiaria = valorDiaria;
        this.situacaoVeiculo = situacaoVeiculo;
        this.situacaoLocacaoVeiculo = situacaoLocacaoVeiculo;
    }

    // Construtor vazio com apenas o ID para herança
    public Veiculo(){
        this.idVeiculo = UUID.randomUUID();
    };

    protected Veiculo(UUID id) {
        this.idVeiculo = Objects.requireNonNull(id);
    }

    // Métodos Exigidos

    public void exibirInformacoesVeiculo(){
        System.out.printf("Situação do veículo placa [%s], modelo %s:\n",this.placa, this.modelo);
        System.out.printf("Marca: %s\nModelo: %s\nAno: %s\nQuilometragem: %s\nVaalor da diária: %",marca,modelo,ano,quilometragem);
    }

    // Cada veículo deve ter sua própria regra para o cálculo do valor da locação
    public abstract Double calcularValorLocacao(Integer numeroDias);


    // Getters

    // Getters
    public UUID getIdVeiculo(){
        return this.idVeiculo;
    }

    public String getPlaca(){
        return this.placa;
    }

    public String getMarca(){
        return this.marca;
    }

    public String getModelo(){
        return this.modelo;
    }

    public String getAno(){
        return this.ano;
    }

    public double getQuilometragem(){
        return this.quilometragem;
    }

    public Double getValorDiaria(){
        return this.valorDiaria;
    }

    public Situacao getSituacaoVeiculo() {
        return situacaoVeiculo;
    }

    @Override
    public boolean estaDisponivel() {
        return this.situacaoVeiculo == Situacao.DISPONIVEL;
    }

    @Override
    public void locar() {
        if (!estaDisponivel()) {
            throw new IllegalStateException("O veículo não está disponível para locação.");
        }
        this.situacaoVeiculo = Situacao.LOCADO;
    }

    @Override
    public void devolver() {
        if (this.situacaoVeiculo != Situacao.LOCADO) {
            throw new IllegalStateException("O veículo não está alugado.");
        }
        this.situacaoVeiculo = Situacao.DISPONIVEL;
    }

    // Mantém a consulta existente para os demais componentes.
    public boolean getDisponibilidade(){
        return estaDisponivel();
    }

    // Setters

    public void setPlaca(String novaPlaca){
        this.placa = novaPlaca;
    }

    public void setMarca(String novaMarca){
        this.marca = novaMarca;
    }

    public void setModelo(String novoModelo){
        this.modelo = novoModelo;
    }

    public void setAno(String novoAno){
        this.ano = novoAno;
    }

    public void setAtualizarQuilometragem(double novaQuilometragem){
        this.quilometragem = novaQuilometragem;
    }

    public void setValorDiaria(Double novoValorDiaria){
        this.valorDiaria = novoValorDiaria;
    }

    public void setAlterarSituacao(Situacao novaSituacao){
        this.situacaoVeiculo = novaSituacao;
    }

    public void setAlterarSituacaoLocacao(SituacaoLocacao novaSituacao){
        this.situacaoLocacaoVeiculo = novaSituacao;
    }

}
