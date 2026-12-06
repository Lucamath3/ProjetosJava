package br.uema.locadora.Model.Utils;

public class Validador {


    // Cliente
    public static boolean validarNome(String nome) {
        return nome != null
                && nome.strip().matches("\\p{L}+( \\p{L}+)*");
    }

    // Fim das validações de cliente
}
