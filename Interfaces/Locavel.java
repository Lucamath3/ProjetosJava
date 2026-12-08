package  br.uema.locadora.Interfaces;

/** Define as operações de locação e devolução de um item. */
public interface Locavel {
    /** Registra a locação do item. */
    void locar();
    /** Registra a devolução do item. */
    void devolver();
    /** @return se o item está disponível para locação */
    boolean estaDisponivel();
}
