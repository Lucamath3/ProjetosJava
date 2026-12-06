package br.uema.locadora.Interfaces;

import java.util.List;

public interface Repositorio<T, ID> {
    void salvar(T entidade);
    T buscarPorId(ID id);
    List<T> listarTodos();
    void atualizar(T entidade);
    boolean remover(ID id);
}
