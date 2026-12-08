package br.uema.locadora.Enums;

/** Define os itens avaliados em uma vistoria. */
public enum TipoItemVistoria {
    PNEUS("Pneus"),
    PINTURA("Pintura"),
    FAROIS("Faróis"),
    INTERIOR("Interior"),
    FREIOS("Freios"),
    COMBUSTIVEL("Combustível");

    private final String descricao;

    TipoItemVistoria(String descricao) {
        this.descricao = descricao;
    }

    public String getDescricao() {
        return descricao;
    }
}
