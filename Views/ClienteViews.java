package br.uema.locadora.Views;

import java.io.UncheckedIOException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.UUID;

import br.uema.locadora.Enums.SituacaoCadastro;
import br.uema.locadora.Model.Pessoa.Cliente;
import br.uema.locadora.Model.Pessoa.ClientePessoaFisica;
import br.uema.locadora.Model.Pessoa.ClientePessoaJuridica;
import br.uema.locadora.Repository.ClienteRepository;
import br.uema.locadora.Services.ClienteService;

/** Interface de linha de comando para o cadastro de clientes. */
public class ClienteViews {
    private final ClienteService service;
    private final Scanner entrada;

    public ClienteViews(ClienteService service, Scanner entrada) {
        this.service = service;
        this.entrada = entrada;
    }

    public static void main(String[] args) {
        new ClienteViews(new ClienteService(new ClienteRepository()),
                new Scanner(System.in)).executar();
    }

    public void executar() {
        while (true) {
            System.out.println("\n+========================================+");
            System.out.println("SISTEMA DE GERENCIAMENTO DE CLIENTES");
            System.out.println("+========================================+");
            System.out.println(
                    "\nClientes:\n1 - Cadastrar\n2 - Consultar\n3 - Listar\n4 - Atualizar\n5 - Remover\n0 - Voltar");
            System.out.print("Selecione uma opção: ");
            if (!entrada.hasNextLine())
                return;
            String opcao = entrada.nextLine().trim();
            try {
                switch (opcao) {
                    case "1":
                        cadastrar();
                        break;
                    case "2":
                        service.consultarClientePorDocumento(
                                ler("\nInforme o CPF ou CNPJ do cliente: ")).ifPresentOrElse(
                                        this::mostrar,
                                        () -> System.out.println("Cliente não encontrado."));
                        break;
                    case "3":
                        List<Cliente> clientes = service.listarClientes();
                        if (clientes.isEmpty())
                            System.out.println("Nenhum cliente cadastrado.");
                        else
                            clientes.forEach(this::mostrar);
                        break;
                    case "4":
                        atualizar();
                        break;
                    case "5":
                        System.out.println(
                                service.removerCliente(lerId()) ? "Cliente removido." : "Cliente não encontrado.");
                        break;
                    case "0":
                        return;
                    default:
                        System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException | DateTimeException erro) {
                System.out.println("Entrada inválida: " + erro.getMessage());
            } catch (UncheckedIOException | IllegalStateException erro) {
                System.out.println("Não foi possível concluir a operação: " + erro.getMessage());
            }
        }
    }

    private void cadastrar() {
        String tipo = ler("Tipo: \n1 - pessoa física,\n 2 - pessoa jurídica: ");
        Cliente cliente;
        if (tipo.equals("1")) {
            cliente = new ClientePessoaFisica(ler("CPF: "), ler("CNH: "),
                    LocalDate.parse(ler("Data de nascimento (AAAA-MM-DD): ")));
        } else if (tipo.equals("2")) {
            cliente = new ClientePessoaJuridica(
                    ler("CNPJ: "), ler("Razão social: "), ler("Responsável legal: "));
        } else {
            System.out.println("Tipo inválido.");
            return;
        }
        preencherComuns(cliente, false);
        boolean cadastrado = cliente instanceof ClientePessoaFisica
                ? service.cadastrarClientePessoaFisica((ClientePessoaFisica) cliente)
                : service.cadastrarClientePessoaJuridica((ClientePessoaJuridica) cliente);
        System.out.println(cadastrado ? "Cliente cadastrado. ID: " + cliente.getIdPessoa()
                : "Dados inválidos ou documento já cadastrado.");
    }

    private void atualizar() {
        Cliente cliente = service.consultarCliente(lerId()).orElse(null);
        if (cliente == null) {
            System.out.println("Cliente não encontrado.");
            return;
        }
        System.out.println("Informe todos os dados atualizados.");
        if (cliente instanceof ClientePessoaFisica) {
            ClientePessoaFisica pf = (ClientePessoaFisica) cliente;
            pf.setCPF(
                    ler("CPF: "));
            pf.setCNH(
                    ler("CNH: "));
            pf.setDataNascimento(LocalDate.parse(
                    ler("Data de nascimento (AAAA-MM-DD): ")));
        } else {
            ClientePessoaJuridica pj = (ClientePessoaJuridica) cliente;
            pj.setCNPJ(
                    ler("CNPJ: "));
            pj.setRazaoSocial(
                    ler("Razão social: "));
            pj.setResponsavelLegal(
                    ler("Responsável legal: "));
        }
        preencherComuns(cliente, true);
        System.out.println(service.atualizarCliente(cliente) ? "Cliente atualizado."
                : "Dados inválidos ou documento já cadastrado.");
    }

    private void preencherComuns(Cliente cliente, boolean atualizacao) {
        cliente.setNomePessoa(ler("Nome: "));
        cliente.setTelefone(ler("Telefone: "));
        cliente.setEmail(ler("E-mail: "));
        cliente.setEndereco(ler("Endereço: "));
        if (atualizacao)
            cliente.setSituacaoCadastro(
                    SituacaoCadastro.valueOf(ler("Situação (ATIVO/INATIVO): ").toUpperCase(Locale.ROOT)));
        else {
            cliente.setDataCadastro(LocalDate.now());
            cliente.setSituacaoCadastro(SituacaoCadastro.ATIVO);
        }
    }

    private void mostrar(Cliente cliente) {
        System.out.println("\nID: " + cliente.getIdPessoa() + "\nNome: " + cliente.getNomePessoa()
                + "\nDocumento: " + cliente.getDocumentoIdentificacao() + "\nTelefone: " + cliente.getTelefone()
                + "\nE-mail: " + cliente.getEmail() + "\nEndereço: " + cliente.getEndereco()
                + "\nCadastro: " + cliente.getDataCadastro() + "\nSituação: " + cliente.getSituacaoCadastro());
        if (cliente instanceof ClientePessoaFisica) {
            ClientePessoaFisica pf = (ClientePessoaFisica) cliente;
            System.out.println("CNH: " + pf.getCNH() + "\nNascimento: " + pf.getDataNascimento());
        } else {
            ClientePessoaJuridica pj = (ClientePessoaJuridica) cliente;
            System.out.println("Razão social: " + pj.getRazaoSocial() + "\nResponsável: " + pj.getResponsavelLegal());
        }
    }

    private UUID lerId() {
        return UUID.fromString(ler("ID do cliente: "));
    }

    private String ler(String mensagem) {
        System.out.print(mensagem);
        if (!entrada.hasNextLine())
            throw new IllegalStateException("Fim da entrada");
        return entrada.nextLine().trim();
    }
}
