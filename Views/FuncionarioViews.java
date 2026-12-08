package br.uema.locadora.Views;

import java.io.UncheckedIOException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;

import br.uema.locadora.Enums.CargoFuncionario;
import br.uema.locadora.Model.Pessoa.Funcionario;
import br.uema.locadora.Services.FuncionarioService;

/** Conduz o cadastro de funcionários no console. */
public class FuncionarioViews {
    private final FuncionarioService service;
    private final Scanner entrada;

    public FuncionarioViews(FuncionarioService service, Scanner entrada) {
        this.service = service;
        this.entrada = entrada;
    }

    public void executar() {
        while (true) {
            System.out.println("\nFuncionários: 1 - Cadastrar | 2 - Consultar | 3 - Listar | 4 - Atualizar | 5 - Remover | 0 - Voltar");
            if (!entrada.hasNextLine()) {
                return;
            }
            String opcao = entrada.nextLine().trim();
            try {
                switch (opcao) {
                    case "1":
                        Funcionario novo = new Funcionario();
                        preencher(novo);
                        System.out.println(service.cadastrar(novo) ? "Funcionário cadastrado." : "Dados inválidos ou CPF ou matrícula já cadastrados.");
                        break;
                    case "2":
                        service.consultar(ler("CPF: ")).ifPresentOrElse(this::mostrar,
                                () -> System.out.println("Funcionário não encontrado."));
                        break;
                    case "3":
                        List<Funcionario> funcionarios = service.listar();
                        if (funcionarios.isEmpty()) {
                            System.out.println("Nenhum funcionário cadastrado.");
                        }
                        else funcionarios.forEach(this::mostrar);
                        break;
                    case "4":
                        Funcionario funcionario = service.consultar(ler("CPF: ")).orElse(null);
                        if (funcionario == null) {
                            System.out.println("Funcionário não encontrado.");
                        }
                        else {
                            System.out.println("Informe todos os dados atualizados.");
                            preencher(funcionario);
                            System.out.println(service.atualizar(funcionario) ? "Funcionário atualizado." : "Dados inválidos ou CPF ou matrícula já cadastrados.");
                        }
                        break;
                    case "5":
                        System.out.println(service.remover(ler("CPF: ")) ? "Funcionário removido ou inativado conforme seu histórico." : "Funcionário não encontrado.");
                        break;
                    case "0": return;
                    default: System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException erro) {
                System.out.println("Entrada inválida: " + erro.getMessage());
            } catch (UncheckedIOException | IllegalStateException erro) {
                System.out.println("Não foi possível concluir a operação: " + erro.getMessage());
                if (!entrada.hasNextLine()) {
                    return;
                }
            }
        }
    }

    private void preencher(Funcionario f) {
        f.setCPF(ler("CPF: "));
        f.setNovaMatricula(ler("Matrícula: "));
        f.setNomePessoa(ler("Nome: "));
        f.setTelefone(ler("Telefone: "));
        f.setEmail(ler("E-mail: "));
        f.setEndereco(ler("Endereço: "));
        f.setNovoCargo(CargoFuncionario.valueOf(ler("Cargo (VENDEDOR/GERENTE/SECRETARIO): ").toUpperCase(Locale.ROOT)));
        f.setNovoSalario(Double.valueOf(ler("Salário: ")));
    }

    private void mostrar(Funcionario f) {
        System.out.println("\nCPF: " + (f.getCPF() == null ? "não informado" : f.getCPF()) + "\nMatrícula: " + f.getMatricula() + "\nNome: " + f.getNomePessoa()
                + "\nTelefone: " + f.getTelefone() + "\nE-mail: " + f.getEmail() + "\nEndereço: " + f.getEndereco()
                + "\nCargo: " + f.getCargoFuncionario() + "\nSalário: " + f.getSalarioFuncionario() + "\nSituação: " + f.getSituacaoCadastro());
    }

    private String ler(String mensagem) {
        System.out.print(mensagem);
        if (!entrada.hasNextLine()) {
            throw new IllegalStateException("Fim da entrada");
        }
        return entrada.nextLine().trim();
    }
}
