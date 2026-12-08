package br.uema.locadora.Model.Veiculo;

import br.uema.locadora.Enums.TipoPartida;

/** Representa uma motocicleta e suas características. */
public class Motocicleta extends Veiculo {

    private Integer cilindrada;
    private TipoPartida tipoPartida;

    public Motocicleta(){
        super();
    }

    public Motocicleta(java.util.UUID id) { super(id); }

    public Motocicleta(Integer cilindrada, TipoPartida tipoPartida){
        this.cilindrada = cilindrada;
        this.tipoPartida = tipoPartida;
    }

    // Método de valorLocação
    // Cada veículo deve ter sua própria regra para o cálculo do valor da locação
    @Override
    public Double calcularValorLocacao(Integer numeroDias) {
        return getValorDiaria() * numeroDias * 0.90;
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
