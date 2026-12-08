package br.uema.locadora.Views;

import java.io.UncheckedIOException;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import java.util.UUID;

import br.uema.locadora.Enums.FormaPagamento;
import br.uema.locadora.Model.Utils.Pagamento;
import br.uema.locadora.Services.PagamentoService;

/** Conduz as operações de pagamento no console. */
public class PagamentoViews {
    private final PagamentoService service;
    private final Scanner entrada;

    public PagamentoViews(PagamentoService service, Scanner entrada) {
        this.service = service;
        this.entrada = entrada;
    }

    public void executar() {
        while (true) {
            System.out.println("\nPagamentos: 1 - Registrar pendente | 2 - Consultar | 3 - Listar | 4 - Quitar | 0 - Voltar");
            if (!entrada.hasNextLine()) {
                return;
            }
            String opcao = entrada.nextLine().trim();
            try {
                switch (opcao) {
                    case "1":
                        UUID idLocacao = lerIdLocacao();
                        FormaPagamento forma = FormaPagamento.valueOf(ler("Forma (PIX/DINHEIRO/CARTAO_CREDITO/CARTAO_DEBITO): ").toUpperCase(Locale.ROOT));
                        mostrar(service.registrar(idLocacao, forma));
                        break;
                    case "2":
                        service.consultar(lerIdLocacao()).ifPresentOrElse(this::mostrar,
                                () -> System.out.println("Pagamento não encontrado."));
                        break;
                    case "3":
                        List<Pagamento> lista = service.listar();
                        if (lista.isEmpty()) {
                            System.out.println("Nenhum pagamento cadastrado.");
                        }
                        else lista.forEach(this::mostrar);
                        break;
                    case "4":
                        UUID id = lerIdLocacao();
                        LocalDate data = LocalDate.parse(ler("Data do pagamento (AAAA-MM-DD): "));
                        mostrar(service.quitar(id, data));
                        break;
                    case "0": return;
                    default: System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException | DateTimeException erro) {
                System.out.println("Entrada inválida: " + erro.getMessage());
            } catch (UncheckedIOException | IllegalStateException erro) {
                System.out.println("Não foi possível concluir a operação: " + erro.getMessage());
                if (!entrada.hasNextLine()) {
                    return;
                }
            }
        }
    }

    private void mostrar(Pagamento p) {
        System.out.println("\nPagamento: " + p.getIdPagamento() + "\nLocação: " + p.getIdLocacao()
                + "\nValor: R$ " + p.getValor().toPlainString() + "\nForma: " + p.getFormaPagamento()
                + "\nSituação: " + p.getSituacao() + "\nData do pagamento: "
                + (p.getDataPagamento() == null ? "não quitado" : p.getDataPagamento()));
    }

    private UUID lerIdLocacao() { return UUID.fromString(ler("Identificador da locação: ")); }

    private String ler(String mensagem) {
        System.out.print(mensagem);
        if (!entrada.hasNextLine()) {
            throw new IllegalStateException("Fim da entrada");
        }
        return entrada.nextLine().trim();
    }
}
