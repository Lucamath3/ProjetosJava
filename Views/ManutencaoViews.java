package br.uema.locadora.Views;

import java.io.UncheckedIOException;
import java.util.List;
import java.util.Scanner;

import br.uema.locadora.Model.Veiculo.Veiculo;
import br.uema.locadora.Services.VeiculoService;

/** Conduz as operações de manutenção de veículos no console. */
public class ManutencaoViews {
    private final VeiculoService service;
    private final Scanner entrada;

    public ManutencaoViews(VeiculoService service, Scanner entrada) {
        this.service = service;
        this.entrada = entrada;
    }

    public void executar() {
        while (true) {
            System.out.println("\nManutenção: 1 - Encaminhar | 2 - Listar veículos em manutenção | 3 - Liberar | 0 - Voltar");
            if (!entrada.hasNextLine()) {
                return;
            }
            String opcao = entrada.nextLine().trim();
            try {
                switch (opcao) {
                    case "1":
                        service.encaminharParaManutencao(lerPlaca());
                        System.out.println("Veículo encaminhado para manutenção.");
                        break;
                    case "2":
                        List<Veiculo> veiculos = service.listarEmManutencao();
                        if (veiculos.isEmpty()) {
                            System.out.println("Nenhum veículo em manutenção.");
                        }
                        else for (Veiculo v : veiculos)
                            System.out.println(v.getPlaca() + " | " + v.getMarca() + " " + v.getModelo()
                                    + " | " + v.getClass().getSimpleName());
                        break;
                    case "3":
                        service.liberarDaManutencao(lerPlaca());
                        System.out.println("Veículo liberado e disponível para locação.");
                        break;
                    case "0": return;
                    default: System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException | IllegalStateException | UncheckedIOException erro) {
                System.out.println("Não foi possível concluir a operação: " + erro.getMessage());
                if (!entrada.hasNextLine()) {
                    return;
                }
            }
        }
    }

    private String lerPlaca() {
        System.out.print("Placa: ");
        if (!entrada.hasNextLine()) {
            throw new IllegalStateException("Fim da entrada");
        }
        return entrada.nextLine().trim();
    }
}
