package br.uema.locadora.Repository;

import br.uema.locadora.Model.Pessoa.ClientePessoaFisica;
import br.uema.locadora.Model.Pessoa.ClientePessoaJuridica;
import br.uema.locadora.Model.Utils.Arquivo;

public class ClienteRepository {

    private Arquivo arquivo;
    private ClientePessoaFisica clientePessoaFisica;
    private ClientePessoaJuridica clientePessoaJuridica;

    // Cadastrar um cliente
    public void cadastrarClientePessoaFisica (ClientePessoaFisica cliente){
        String caminhoArquivo = "ClientePessoaFisica/" + cliente.getIdPessoa(); // O caminho do arquivo é a pasta + id
        
    }
}
