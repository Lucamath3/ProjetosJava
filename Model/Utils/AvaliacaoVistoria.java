package br.uema.locadora.Model.Utils;

import java.util.List;
import br.uema.locadora.Enums.TipoItemVistoria;

/** Avaliações dos itens e observações informadas para uma vistoria. */
public class AvaliacaoVistoria {
    private final List<String> avaliacoes;
    private final String observacao;
    private final String danos;
    
    /**
     * Cria uma avaliação para todos os itens, na ordem de {@link TipoItemVistoria}.
     * O combustível deve ser um percentual inteiro de 0 a 100; os demais itens
     * aceitam BOM, REGULAR ou DANIFICADO.
     * @param avaliacoes valores dos itens da vistoria
     * @param observacao observação geral, ou {@code null} para texto vazio
     * @param danos descrição de danos, ou {@code null} para texto vazio
     * @throws IllegalArgumentException se a quantidade ou o valor dos itens for inválido
     */
    public AvaliacaoVistoria(List<String> avaliacoes, String observacao, String danos) {
        if (avaliacoes == null || avaliacoes.size() != TipoItemVistoria.values().length)
            throw new IllegalArgumentException("Informe a avaliação de todos os itens da vistoria.");
        this.avaliacoes = List.copyOf(avaliacoes);
        int indice = 0;
        for (TipoItemVistoria item : TipoItemVistoria.values()) {
            String avaliacao = this.avaliacoes.get(indice);
            if (item == TipoItemVistoria.COMBUSTIVEL) {
                validarCombustivel(avaliacao);
            } else if (!List.of("BOM", "REGULAR", "DANIFICADO").contains(avaliacao)) {
                throw new IllegalArgumentException("Avaliação inválida para " + item.getDescricao() + ".");
            }
            indice++;
        }
        this.observacao = observacao == null ? "" : observacao;
        this.danos = danos == null ? "" : danos;
    }

    public List<String> getAvaliacoes() { 
        return avaliacoes; }

    public String getObservacao() { 
        return observacao; }
    
    public String getDanos() { 
        return danos; }

    /**
     * Valida a avaliação do combustível. Não pode ser negativo e nem ser maior que 100%.
     * @param avaliacao
     */
    private void validarCombustivel(String avaliacao) {
        try {
            int combustivel = Integer.parseInt(avaliacao);
            if (combustivel < 0 || combustivel > 100) {
                throw new NumberFormatException();
            }
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException("O combustível deve ser um percentual inteiro entre 0 e 100.");
        }
    }

    /**
     * Adiciona os itens avaliados e a observação à vistoria informada.
     * @param vistoria vistoria que receberá os dados
     */
    public void preencher(Vistoria vistoria) {
        vistoria.setObservacao(observacao);
        int indice = 0;
        for (TipoItemVistoria item : TipoItemVistoria.values()) {
            vistoria.adicionarItem(
                new ItemVistoria(item.getDescricao(), avaliacoes.get(indice), "")
            );
            indice++;
        }
    }
}
