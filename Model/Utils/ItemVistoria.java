package br.uema.locadora.Model.Utils;

import java.io.Serializable;
import java.util.UUID;

/** Representa a avaliação de um item em uma vistoria. */
public class ItemVistoria implements Serializable {
    private final UUID idItemVistoria;
    private String descricao;
    private String condicao;
    private String observacao;

    public ItemVistoria() {
        this.idItemVistoria = UUID.randomUUID();
    }

    public ItemVistoria(String descricao, String condicao, String observacao) {
        this();
        this.descricao = descricao;
        this.condicao = condicao;
        this.observacao = observacao;
    }

    public UUID getIdItemVistoria() {
        return idItemVistoria;
    }

    public String getDescricao() {
        return descricao;
    }

    public void setDescricao(String descricao) {
        this.descricao = descricao;
    }

    public String getCondicao() {
        return condicao;
    }

    public void setCondicao(String condicao) {
        this.condicao = condicao;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }
}
