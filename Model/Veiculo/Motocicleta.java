package Locadora.br.uema.locadora.Model.Veiculo;

import Locadora.br.uema.locadora.Enums.TipoPartida;

public class Motocicleta extends Veiculo {

    private Integer cilindrada;
    private TipoPartida tipoPartida;

    public Motocicleta(){
        super();
    }

    public Motocicleta(Integer cilindrada, TipoPartida tipoPartida){
        this.cilindrada = cilindrada;
        this.tipoPartida = tipoPartida;
    }

    // Método de valorLocação
    // Cada veículo deve ter sua própria regra para o cálculo do valor da locação
    public Double calcularValorLocacao(Integer numeroDias) {
        return this.getValorDiaria()*numeroDias;
    }

    //Getters

    public Integer getCilindradas(){
        return this.cilindrada;
    }

    public TipoPartida getTipoPartida(){
        return this.tipoPartida;
    }

    //Setters

    public void setCilindrada(Integer cilindrada){
        this.cilindrada = cilindrada;
    }

    public void setTipoPartida(TipoPartida tipoPartida){
        this.tipoPartida = tipoPartida;
    }
}
