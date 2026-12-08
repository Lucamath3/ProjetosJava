package br.uema.locadora.Model.Veiculo;

/** Representa um veículo utilitário e sua capacidade de carga. */
public class Utilitario extends Veiculo{

    private Double capacidadeCarga; //Toneladas
    private Double volumeArmazenamento; //m³

    public Utilitario(){
        super();
    }

    public Utilitario(java.util.UUID id) { super(id); }

    public Utilitario(Double capacidadeCarga, Double volumeArmazenamento){
        this.capacidadeCarga = capacidadeCarga;
        this.volumeArmazenamento = volumeArmazenamento;
    }

    //Métodos
    // Cada veículo deve ter sua própria regra para o cálculo do valor da locação
    @Override
    public Double calcularValorLocacao(Integer numeroDias) {
        return getValorDiaria() * numeroDias * 1.15;
    }


    // Getters
    public Double getCapacidadeCarga(){
        return this.capacidadeCarga;
    }

    public Double getVolumeArmazenamento(){
        return this.volumeArmazenamento;
    }


    // Setters
    public void setCapacidadeCarga(Double novaCapacidade){
        this.capacidadeCarga = novaCapacidade;
    }

    public void setCapacidadeVolumeArmazenamento(Double novaCapacidadeVolume){
        this.volumeArmazenamento = novaCapacidadeVolume;
    }
}
