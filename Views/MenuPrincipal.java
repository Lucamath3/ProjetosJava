package br.uema.locadora.Views;

import java.util.Scanner;

import br.uema.locadora.Repository.ClienteRepository;
import br.uema.locadora.Repository.FuncionarioRepository;
import br.uema.locadora.Repository.VeiculoRepository;
import br.uema.locadora.Repository.LocacaoRepository;
import br.uema.locadora.Repository.PagamentoRepository;
import br.uema.locadora.Services.ClienteService;
import br.uema.locadora.Services.FuncionarioService;
import br.uema.locadora.Services.VeiculoService;
import br.uema.locadora.Services.LocacaoService;
import br.uema.locadora.Services.PagamentoService;
import br.uema.locadora.Services.RelatorioService;

/**
 * Ponto de entrada da aplicação e menu para acessar os módulos.
 */
public class MenuPrincipal {
    
    // Variáveis de classe 
    // Injeção de dependências na classe do Menu principal
    private final Scanner entrada;
    private final ClienteViews clientes;
    private final FuncionarioViews funcionarios;
    private final VeiculoViews veiculos;
    private final LocacaoViews locacoes;
    private final PagamentoViews pagamentos;
    private final ManutencaoViews manutencao;
    private final RelatorioViews relatorios;

    /**
     * Prepara os módulos acessíveis pelo menu.
     * @param entrada leitor compartilhado das opções do usuário
     * @param clientes tela de gerenciamento de clientes
     */
    public MenuPrincipal(Scanner entrada, ClienteViews clientes) {
        this.entrada = entrada;
        this.clientes = clientes;
        FuncionarioService funcionarioService = new FuncionarioService(new FuncionarioRepository());
        VeiculoService veiculoService = new VeiculoService(new VeiculoRepository());
        this.funcionarios = new FuncionarioViews(funcionarioService, entrada);
        this.veiculos = new VeiculoViews(veiculoService, entrada);
        this.manutencao = new ManutencaoViews(veiculoService, entrada);
        this.locacoes = new LocacaoViews(new LocacaoService(new ClienteService(new ClienteRepository()),
                funcionarioService, veiculoService, new LocacaoRepository()), entrada);
        PagamentoService pagamentoService = new PagamentoService(new LocacaoRepository(), new PagamentoRepository());
        this.pagamentos = new PagamentoViews(pagamentoService, entrada);
        this.relatorios = new RelatorioViews(new RelatorioService(new ClienteService(new ClienteRepository()),
                veiculoService, pagamentoService, new LocacaoRepository()), entrada);
    }

    /**
     * Inicia a aplicação no console.
     * @param args argumentos de linha de comando
     */
    public static void main(String[] args) {
        try (Scanner entrada = new Scanner(System.in)) {
            ClienteService service = new ClienteService(new ClienteRepository());
            new MenuPrincipal(entrada, new ClienteViews(service, entrada)).executar();
        }
    }

    /** Exibe o menu e encaminha as opções até o encerramento ou fim da entrada. */
    public void executar() {
        while (true) {
            System.out.println("\n=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+");
            System.out.println("=+=+=+=+=+=+=+=+ SISTEMA DE LOCADORA 100% VÍDEO =+=+=+=+=+=+=+=+");
            System.out.println("=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+=+");
            System.out.println("1.  Gerenciar clientes");
            System.out.println("2.  Gerenciar funcionários");
            System.out.println("3.  Gerenciar veículos");
            System.out.println("4.  Realizar locação");
            System.out.println("5.  Realizar devolução");
            System.out.println("6.  Gerenciar vistorias");
            System.out.println("7.  Gerenciar pagamentos");
            System.out.println("8.  Gerenciar manutenção");
            System.out.println("9.  Consultas e relatórios");
            System.out.println("10. Encerrar sistema");
            System.out.println("========================================");
            System.out.print("Selecione uma opção: ");
            if (!entrada.hasNextLine()) {
                return;
            }
            switch (entrada.nextLine().trim()) {
                case "1":
                    clientes.executar();
                    break;
                case "2":
                    funcionarios.executar();
                    break;
                case "3":
                    veiculos.executar();
                    break;
                case "4":
                    locacoes.executar();
                    break;
                case "5":
                    locacoes.devolver();
                    break;
                case "6":
                    locacoes.listarVistorias();
                    break;
                case "7":
                    pagamentos.executar();
                    break;
                case "8":
                    manutencao.executar();
                    break;
                case "9":
                    relatorios.executar();
                    break;
                case "10":
                    System.out.println("Sistema encerrado.");
                    return;
                default:
                    System.out.println("Opção inválida.");
            }
        }
    }
}
