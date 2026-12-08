package br.uema.locadora.Model.Utils;

import java.time.LocalDate;

import br.uema.locadora.Model.Pessoa.Cliente;
import br.uema.locadora.Model.Pessoa.ClientePessoaFisica;
import br.uema.locadora.Model.Pessoa.ClientePessoaJuridica;
import br.uema.locadora.Model.Pessoa.Pessoa;

/** Verificações de formato e consistência dos dados cadastrais. */
public final class Validador {
    private Validador() {
    }

    public static boolean validarPessoa(Pessoa pessoa) {
        return pessoa != null && validarNome(pessoa)
                && validarTelefone(pessoa.getTelefone())
                && validarEmail(pessoa.getEmail())
                && textoPreenchido(pessoa.getEndereco());
    }

    public static boolean validarCliente(Cliente cliente) {
        if (!validarPessoa(cliente) || cliente.getDataCadastro() == null
                || cliente.getDataCadastro().isAfter(LocalDate.now())
                || cliente.getSituacaoCadastro() == null) {
            return false;
        }
        if (cliente instanceof ClientePessoaFisica) {
            ClientePessoaFisica pessoa = (ClientePessoaFisica) cliente;
            return validarCPF(pessoa.getDocumentoIdentificacao())
                    && validarCNH(pessoa.getCNH())
                    && pessoa.getDataNascimento() != null
                    && !pessoa.getDataNascimento().isAfter(LocalDate.now())
                    && !pessoa.getDataNascimento().isAfter(cliente.getDataCadastro());
        }
        if (cliente instanceof ClientePessoaJuridica) {
            ClientePessoaJuridica pessoa = (ClientePessoaJuridica) cliente;
            return validarCNPJ(pessoa.getDocumentoIdentificacao())
                    && textoPreenchido(pessoa.getRazaoSocial())
                    && textoPreenchido(pessoa.getResponsavelLegal());
        }
        return false;
    }

    public static boolean validarNome(Pessoa pessoa) {
        return pessoa != null && textoPreenchido(pessoa.getNomePessoa());
    }

    public static boolean validarTelefone(String telefone) {
        if (telefone == null || !telefone.matches("(?:\\([0-9]{2}\\) ?|[0-9]{2} ?)?[0-9]{4,5}-?[0-9]{4}")) {
            return false;
        }
        return true;
    }

    public static boolean validarEmail(String email) {
        return email != null && email.length() <= 254
                && email.matches("[A-Za-z0-9.!#$%&'*+/=?^_`{|}~-]+@[A-Za-z0-9-]+(?:\\.[A-Za-z0-9-]+)+")
                && !email.startsWith(".") && !email.contains("..")
                && email.indexOf('.') != email.indexOf('@') - 1;
    }

    /** Verifica apenas o formato do número, não sua situação perante o órgão emissor. */
    public static boolean validarCNH(String cnh) {
        return cnh != null && cnh.matches("[0-9]{11}") && !digitosIguais(cnh);
    }

    public static boolean validarCPF(String cpf) {
        if (cpf == null || !cpf.matches("(?:[0-9]{11}|[0-9]{3}\\.[0-9]{3}\\.[0-9]{3}-[0-9]{2})")) {
            return false;
        }
        String numeros = cpf.replace(".", "").replace("-", "");
        return !digitosIguais(numeros)
                && verificarDigito(numeros, 9, new int[] {10, 9, 8, 7, 6, 5, 4, 3, 2})
                && verificarDigito(numeros, 10, new int[] {11, 10, 9, 8, 7, 6, 5, 4, 3, 2});
    }

    public static boolean validarCNPJ(String cnpj) {
        if (cnpj == null || !cnpj.matches("(?:[0-9]{14}|[0-9]{2}\\.[0-9]{3}\\.[0-9]{3}/[0-9]{4}-[0-9]{2})")) {
            return false;
        }
        // Valida se o CNPJ possui números válidos, removendo . / e -
        String numeros = cnpj.replace(".", "").replace("/", "").replace("-", "");
        return !digitosIguais(numeros)
                && verificarDigito(numeros, 12, new int[] {5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2})
                && verificarDigito(numeros, 13, new int[] {6, 5, 4, 3, 2, 9, 8, 7, 6, 5, 4, 3, 2});
    }

    private static boolean verificarDigito(String numero, int posicao, int[] pesos) {
        int soma = 0;
        for (int i = 0; i < pesos.length; i++) {
            soma += (numero.charAt(i) - '0') * pesos[i];
        }
        int resto = soma % 11;
        int digito = resto < 2 ? 0 : 11 - resto;
        return numero.charAt(posicao) - '0' == digito;
    }

    private static boolean digitosIguais(String numero) {
        for (int i = 1; i < numero.length(); i++) {
            if (numero.charAt(i) != numero.charAt(0)) {
                return false;
            }
        }
        return true;
    }

    private static boolean textoPreenchido(String texto) {
        return texto != null && !texto.isBlank() && texto.indexOf(';') < 0
                && texto.indexOf('\n') < 0 && texto.indexOf('\r') < 0;
    }
}
