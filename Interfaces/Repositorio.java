package br.uema.locadora.Interfaces;

import java.util.List;
import java.util.Optional;

public interface Repositorio<T, ID> {
    boolean salvar(T entidade);
    Optional<T> buscarPorId(ID id);
    List<T> listarTodos();
    boolean atualizar(T entidade);
    boolean remover(ID id);
}
