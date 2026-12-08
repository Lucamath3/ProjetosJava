package br.uema.locadora.Interfaces;

import java.util.List;
import java.util.Optional;

/** Define operações de persistência e consulta para entidades.
 *
 * @param <T> tipo da entidade persistida
 * @param <ID> tipo do identificador da entidade
  */
public interface Repositorio<T, ID> {
    /**
     * Persiste uma entidade.
     * @param entidade entidade a salvar
     * @return resultado da operação
     */
    boolean salvar(T entidade);
    /**
     * Busca uma entidade pelo identificador.
     * @param id identificador da entidade
     * @return entidade encontrada ou um resultado vazio
     */
    Optional<T> buscarPorId(ID id);
    /** @return entidades armazenadas */
    List<T> listarTodos();
    /**
     * Atualiza uma entidade armazenada.
     * @param entidade entidade com os dados atualizados
     * @return resultado da operação
     */
    boolean atualizar(T entidade);
    /**
     * Remove uma entidade pelo identificador.
     * @param id identificador da entidade
     * @return resultado da operação
     */
    boolean remover(ID id);
}
