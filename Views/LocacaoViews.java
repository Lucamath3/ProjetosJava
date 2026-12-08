package br.uema.locadora.Views;

import java.io.UncheckedIOException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.Scanner;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.math.BigDecimal;

import br.uema.locadora.Model.Utils.Locacao;
import br.uema.locadora.Model.Utils.AvaliacaoVistoria;
import br.uema.locadora.Model.Utils.CustoAdicional;
import br.uema.locadora.Services.LocacaoService;
import br.uema.locadora.Enums.Situacao;
import br.uema.locadora.Enums.TipoItemVistoria;

/** Conduz os fluxos de locação, devolução e consulta de vistorias no console. */
public class LocacaoViews {
    private final LocacaoService service;
    private final Scanner entrada;

    public LocacaoViews(LocacaoService service, Scanner entrada) {
        this.service = service;
        this.entrada = entrada;
    }

    public void executar() {
        try {
            String cliente = ler("CPF ou CNPJ do cliente: ");
            String funcionario = ler("CPF do funcionário: ");
            String placa = ler("Placa do veículo: ");
            LocalDate retirada = LocalDate.parse(ler("Data de retirada (AAAA-MM-DD): "));
            LocalDate devolucao = LocalDate.parse(ler("Data prevista para devolução (AAAA-MM-DD): "));
            double quilometragem = Double.parseDouble(ler("Quilometragem inicial: "));
            AvaliacaoVistoria vistoria = lerVistoria(false);
            Locacao locacao = service.realizar(cliente, funcionario, placa, retirada, devolucao, quilometragem, vistoria);
            System.out.printf("Locação registrada. Identificador: %s%nValor previsto: R$ %.2f%n",
                    locacao.getIdLocacao(), locacao.getValorTotal());
        } catch (IllegalArgumentException | DateTimeException erro) {
            System.out.println("Entrada inválida: " + erro.getMessage());
        } catch (UncheckedIOException | IllegalStateException erro) {
            System.out.println("Não foi possível registrar a locação: " + erro.getMessage());
        }
    }

    public void devolver() {
        try {
            String placa = ler("Placa do veículo: ");
            LocalDate data = LocalDate.parse(ler("Data da devolução (AAAA-MM-DD): "));
            double quilometragem = Double.parseDouble(ler("Quilometragem final: "));
            AvaliacaoVistoria vistoria = lerVistoria(true);
            List<CustoAdicional> custos = lerCustos();
            Situacao situacao = Situacao.valueOf(ler("Situação do veículo (DISPONIVEL/MANUTENCAO): ").toUpperCase(Locale.ROOT));
            double valor = service.devolver(placa, data, quilometragem, vistoria, custos, situacao);
            System.out.printf("Devolução e vistoria registradas. Valor final: R$ %.2f%n", valor);
        } catch (IllegalArgumentException | DateTimeException erro) {
            System.out.println("Entrada inválida: " + erro.getMessage());
        } catch (UncheckedIOException | IllegalStateException erro) {
            System.out.println("Não foi possível registrar a devolução: " + erro.getMessage());
        }
    }

    private List<CustoAdicional> lerCustos() {
        List<CustoAdicional> custos = new ArrayList<>();
        System.out.println("Despesas adicionais: informe danos, limpeza, combustível ou outras despesas.");
        while (true) {
            String descricao = ler("Descrição (vazio para concluir): ");
            if (descricao.isEmpty()) {
                return custos;
            }
            custos.add(new CustoAdicional(descricao, new BigDecimal(ler("Valor: R$ "))));
        }
    }

    public void listarVistorias() {
        try {
            List<String> vistorias = service.listarVistorias(ler("Placa do veículo: "));
            if (vistorias.isEmpty()) {
                System.out.println("Nenhuma vistoria encontrada.");
            }
            else vistorias.forEach(v -> System.out.println("\n" + v));
        } catch (IllegalArgumentException | IllegalStateException | UncheckedIOException erro) {
            System.out.println("Não foi possível consultar as vistorias: " + erro.getMessage());
        }
    }

    private AvaliacaoVistoria lerVistoria(boolean devolucao) {
        List<String> avaliacoes = new ArrayList<>();
        System.out.println(devolucao ? "Vistoria de devolução:" : "Vistoria de retirada:");
        for (TipoItemVistoria item : TipoItemVistoria.values()) {
            if (item != TipoItemVistoria.COMBUSTIVEL)
                avaliacoes.add(ler(item.getDescricao() + " (BOM/REGULAR/DANIFICADO): ").toUpperCase(Locale.ROOT));
        }
        avaliacoes.add(ler("Combustível (0 a 100%): "));
        String observacao = ler("Observações (opcional): ");
        String danos = devolucao ? ler("Danos identificados (opcional): ") : "";
        return new AvaliacaoVistoria(avaliacoes, observacao, danos);
    }

    private String ler(String mensagem) {
        System.out.print(mensagem);
        if (!entrada.hasNextLine()) {
            throw new IllegalStateException("Fim da entrada");
        }
        return entrada.nextLine().trim();
    }
}
