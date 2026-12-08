package br.uema.locadora.Model.Veiculo;

import java.util.UUID;

import br.uema.locadora.Enums.TipoCambio;

/** Representa um automóvel disponível para locação. */
public class Automovel extends Veiculo {

    private Integer quantidadePortas;
    private Integer quantidadePassageiros;
    private TipoCambio tipoCambio;

    public Automovel(){
        super();
    }

    public Automovel(UUID id) { super(id); }

    @Override
    public Double calcularValorLocacao(Integer numeroDias) {
        return getValorDiaria() * numeroDias;
    }

    public Automovel(Integer quantidadePortas, Integer quantidadePassageiros, 
        TipoCambio tipoCambio){
        this.quantidadePassageiros = quantidadePassageiros;
        this.quantidadePortas = quantidadePortas;
        this.tipoCambio = tipoCambio;
    }

    // Getters

    public Integer getQuantidadePortas(){
        return this.quantidadePortas;
    }

    public Integer getQuantiadePassageiros(){
        return this.quantidadePassageiros;
    }

    public TipoCambio getTipoCambio(){
        return this.tipoCambio;
    }

    // Setters
    
    public void setQuantidadePortaas(Integer quantidadePortas){
        this.quantidadePortas = quantidadePortas;
    }

    public void setQuantidadePassageiros(Integer quantidaePassgeiros){
        this.quantidadePassageiros = quantidaePassgeiros;
    }

    public void setTipoCambio(TipoCambio tipoCambio){
        this.tipoCambio = tipoCambio;
    }

}
