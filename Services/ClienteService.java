package br.uema.locadora.Services;

import java.util.Objects;
import java.util.List;
import java.util.Optional;

import br.uema.locadora.Model.Pessoa.Cliente;
import br.uema.locadora.Model.Pessoa.ClientePessoaFisica;
import br.uema.locadora.Model.Pessoa.ClientePessoaJuridica;
import br.uema.locadora.Model.Utils.Validador;
import br.uema.locadora.Repository.ClienteRepository;

/** Coordena o cadastro e a consulta de clientes. */
public class ClienteService {
    private final ClienteRepository clienteRepository;

    public ClienteService(ClienteRepository clienteRepository) {
        this.clienteRepository = Objects.requireNonNull(clienteRepository, "Repositório obrigatório");
    }

    /** Retorna false quando os dados são inválidos ou o documento já está cadastrado. */
    public boolean cadastrarClientePessoaFisica(ClientePessoaFisica cliente) {
        return Validador.validarCliente(cliente)
                && clienteRepository.salvar(cliente);
    }

    /** Retorna false quando os dados são inválidos ou o documento já está cadastrado. */
    public boolean cadastrarClientePessoaJuridica(ClientePessoaJuridica cliente) {
        return Validador.validarCliente(cliente)
                && clienteRepository.salvar(cliente);
    }

 
    public Optional<Cliente> consultarClientePorDocumento(String documento) {
        if (!Validador.validarCPF(documento) && !Validador.validarCNPJ(documento)) {
            throw new IllegalArgumentException("CPF ou CNPJ inválido.");
        }
        return clienteRepository.buscarPorDocumento(documento);
    }

    public List<Cliente> listarClientes() {
        return clienteRepository.listarTodos();
    }

    /** Retorna false se os dados forem inválidos, o cliente não existir ou o documento estiver em uso. */
    public boolean atualizarCliente(Cliente cliente) {
        return Validador.validarCliente(cliente) && clienteRepository.atualizar(cliente);
    }

    public boolean removerCliente(String documento) {
        return consultarClientePorDocumento(documento)
                .map(cliente -> clienteRepository.remover(cliente.getIdPessoa()))
                .orElse(false);
    }
}
