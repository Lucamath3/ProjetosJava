package br.uema.locadora.Model.Utils;

import java.io.Serializable;

/**
 * Classe responsável pelo endereçamento 
 * Endereco
 */
public class Endereco {

    private String rua;
    private String bairro;
    private String cidade;
    private String estado;
    private Integer numeroCasa;

    // Construtor vazio
    public Endereco() {
    }

    // Construtor completo
    public Endereco(String rua, String bairro, String cidade,
                    String estado, Integer numeroCasa) {
        this.rua = rua;
        this.bairro = bairro;
        this.cidade = cidade;
        this.estado = estado;
        this.numeroCasa = numeroCasa;
    }

    // Getters
    public String getRua() {
        return rua;
    }

    public String getBairro() {
        return bairro;
    }

    public String getCidade() {
        return cidade;
    }

    public String getEstado() {
        return estado;
    }

    public Integer getNumeroCasa() {
        return numeroCasa;
    }

    // Setters
    public void setRua(String rua) {
        this.rua = rua;
    }

    public void setBairro(String bairro) {
        this.bairro = bairro;
    }

    public void setCidade(String cidade) {
        this.cidade = cidade;
    }

    public void setEstado(String estado) {
        this.estado = estado;
    }

    public void setNumeroCasa(Integer numeroCasa) {
        this.numeroCasa = numeroCasa;
    }
}