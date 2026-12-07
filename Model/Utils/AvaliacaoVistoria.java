package br.uema.locadora.Model.Utils;

import java.util.List;
import br.uema.locadora.Enums.TipoItemVistoria;

    /**
     * Registrar as condições do veículo na retirada ou devolução.
     * @param avaliacoes
     * @param observacao
     * @param danos
     */

public class AvaliacaoVistoria {
    private final List<String> avaliacoes;
    private final String observacao;
    private final String danos;
    
    // Verifica se as avaliações não são vazias e se correspondem a todos os campos da vistoria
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
            if (combustivel < 0 || combustivel > 100) throw new NumberFormatException();
        } catch (NumberFormatException erro) {
            throw new IllegalArgumentException("O combustível deve ser um percentual inteiro entre 0 e 100.");
        }
    }

    /**
     * Valida os campos da vistoria, exceto a validação de combustível
     * @param vistoria avaliação com os campos da vistoria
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
