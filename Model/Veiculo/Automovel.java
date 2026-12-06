package Locadora.br.uema.locadora.Model.Veiculo;

import Locadora.br.uema.locadora.Enums.TipoCambio;

public class Automovel extends Veiculo {

    private Integer quantidadePortas;
    private Integer quantidadePassageiros;
    private TipoCambio tipoCambio;

    public Automovel(){
        super();
    }

    public Automovel(Integer quantidadePortas, Integer quantidadePassageiros, 
        TipoCambio tipoCambio){
        this.quantidadePassageiros = quantidadePassageiros;
        this.quantidadePortas = quantidadePortas;
        this.tipoCambio = tipoCambio;
    }

    // Getters

    Integer getQuantidadePortas(){
        return this.quantidadePortas;
    }

    Integer getQuantiadePassageiros(){
        return this.quantidadePassageiros;
    }

    TipoCambio getTipoCambio(){
        return this.tipoCambio;
    }

    // Setters
    
    void setQuantidadePortaas(Integer quantidadePortas){
        this.quantidadePortas = quantidadePortas;
    }

    void setQuantidadePassageiros(Integer quantidaePassgeiros){
        this.quantidadePassageiros = quantidaePassgeiros;
    }

    void setTipoCambio(TipoCambio tipoCambio){
        this.tipoCambio = tipoCambio;
    }

}
