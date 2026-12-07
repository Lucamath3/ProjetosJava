package br.uema.locadora.Model.Utils;

import java.util.List;

/** Avaliações obrigatórias de uma vistoria, na ordem exibida ao usuário. */
public class AvaliacaoVistoria {
    public static final List<String> ITENS = List.of("Pneus", "Pintura", "Faróis", "Interior", "Freios", "Combustível");
    private final List<String> avaliacoes;
    private final String observacao;
    private final String danos;

    public AvaliacaoVistoria(List<String> avaliacoes, String observacao, String danos) {
        if (avaliacoes == null || avaliacoes.size() != ITENS.size())
            throw new IllegalArgumentException("Informe a avaliação de todos os itens da vistoria.");
        this.avaliacoes = List.copyOf(avaliacoes);
        for (int i = 0; i < 5; i++) {
            if (!List.of("BOM", "REGULAR", "DANIFICADO").contains(this.avaliacoes.get(i)))
                throw new IllegalArgumentException("Avaliação inválida para " + ITENS.get(i) + ".");
        }
        try {
            int combustivel = Integer.parseInt(this.avaliacoes.get(5));
            if (combustivel < 0 || combustivel > 100) throw new NumberFormatException();
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException("O combustível deve ser um percentual inteiro entre 0 e 100.");
        }
        this.observacao = observacao == null ? "" : observacao;
        this.danos = danos == null ? "" : danos;
    }

    public List<String> getAvaliacoes() { return avaliacoes; }
    public String getObservacao() { return observacao; }
    public String getDanos() { return danos; }

    public void preencher(Vistoria vistoria) {
        vistoria.setObservacao(observacao);
        for (int i = 0; i < ITENS.size(); i++)
            vistoria.adicionarItem(new ItemVistoria(ITENS.get(i), avaliacoes.get(i), ""));
    }
}
