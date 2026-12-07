package br.uema.locadora.Views;

import java.util.Scanner;

import br.uema.locadora.Repository.ClienteRepository;
import br.uema.locadora.Services.ClienteService;

/** Ponto de entrada da aplicação e menu para acessar os módulos. */
public class MenuPrincipal {
    private final Scanner entrada;
    private final ClienteViews clientes;

    public MenuPrincipal(Scanner entrada, ClienteViews clientes) {
        this.entrada = entrada;
        this.clientes = clientes;
    }

    public static void main(String[] args) {
        try (Scanner entrada = new Scanner(System.in)) {
            ClienteService service = new ClienteService(new ClienteRepository());
            new MenuPrincipal(entrada, new ClienteViews(service, entrada)).executar();
        }
    }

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
            if (!entrada.hasNextLine()) return;
            switch (entrada.nextLine().trim()) {
                case "1":
                    clientes.executar();
                    break;
                case "2":
                case "3":
                case "4":
                case "5":
                case "6":
                case "7":
                case "8":
                case "9":
                    System.out.println("Funcionalidade ainda não implementada.");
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
