package br.uema.locadora.Views;

import java.io.UncheckedIOException;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.Map;
import java.util.Scanner;
import java.util.UUID;
import java.util.stream.Collectors;

import br.uema.locadora.Enums.Situacao;
import br.uema.locadora.Model.Pessoa.Cliente;
import br.uema.locadora.Model.Utils.Pagamento;
import br.uema.locadora.Model.Utils.ResumoLocacao;
import br.uema.locadora.Model.Veiculo.Veiculo;
import br.uema.locadora.Services.RelatorioService;

/** Apresenta consultas e relatórios no console. */
public class RelatorioViews {
    private final RelatorioService service;
    private final Scanner entrada;

    public RelatorioViews(RelatorioService service, Scanner entrada) {
         this.service = service; this.entrada = entrada; 
        }

    public void executar() {
        while (true) {
            System.out.println("\nRelatórios:\n1 - Clientes\n2 - Todos os veículos\n3 - Veículos disponíveis"
                    + "\n4 - Veículos locados\n5 - Veículos em manutenção\n6 - Locações por cliente"
                    + "\n7 - Locações por veículo\n8 - Locações em atraso\n9 - Pagamentos pendentes\n0 - Voltar");
            if (!entrada.hasNextLine()) {
                return;
            }
            String opcao = entrada.nextLine().trim();
            try {
                switch (opcao) {
                    case "1": mostrarClientes(); break;
                    case "2": mostrarVeiculos(service.veiculos()); break;
                    case "3": mostrarVeiculos(service.veiculosPorSituacao(Situacao.DISPONIVEL)); break;
                    case "4": mostrarVeiculos(service.veiculosPorSituacao(Situacao.LOCADO)); break;
                    case "5": mostrarVeiculos(service.veiculosPorSituacao(Situacao.MANUTENCAO)); break;
                    case "6": mostrarLocacoes(service.locacoesDoCliente(ler("CPF ou CNPJ do cliente: ")), false); break;
                    case "7": mostrarLocacoes(service.locacoesDoVeiculo(ler("Placa do veículo: ")), false); break;
                    case "8": mostrarLocacoes(service.locacoesEmAtraso(LocalDate.now()), true); break;
                    case "9": mostrarPagamentos(); break;
                    case "0": return;
                    default: System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException | IllegalStateException | UncheckedIOException erro) {
                System.out.println("Não foi possível gerar o relatório: " + erro.getMessage());
                if (!entrada.hasNextLine()) {
                    return;
                }
            }
        }
    }

    private void mostrarClientes() {
        List<Cliente> clientes = service.clientes();
        if (clientes.isEmpty()) { System.out.println("Nenhum cliente cadastrado."); return; }
        for (Cliente c : clientes) System.out.println("\nNome: " + c.getNomePessoa() + " | CPF/CNPJ: " + c.getDocumentoIdentificacao()
                + " | Situação: " + c.getSituacaoCadastro() + "\nTelefone: " + c.getTelefone() + " | E-mail: " + c.getEmail()
                + " | Endereço: " + c.getEndereco() + " | Cadastro: " + c.getDataCadastro());
    }

    private void mostrarVeiculos(List<Veiculo> veiculos) {
        if (veiculos.isEmpty()) { System.out.println("Nenhum veículo encontrado."); return; }
        for (Veiculo v : veiculos) System.out.println("\nPlaca: " + v.getPlaca() + " | Categoria: " + v.getClass().getSimpleName()
                + " | " + v.getMarca() + " " + v.getModelo() + " | Ano: " + v.getAno()
                + " | Quilometragem: " + v.getQuilometragem() + " | Diária: R$ " + v.getValorDiaria()
                + " | Situação: " + v.getSituacaoVeiculo());
    }

    private void mostrarLocacoes(List<ResumoLocacao> locacoes, boolean atraso) {
        if (locacoes.isEmpty()) { System.out.println("Nenhuma locação encontrada."); return; }
        Map<UUID, Cliente> clientes = service.clientes().stream().collect(Collectors.toMap(Cliente::getIdPessoa, c -> c));
        Map<UUID, Veiculo> veiculos = service.veiculos().stream().collect(Collectors.toMap(Veiculo::getIdVeiculo, v -> v));
        for (ResumoLocacao l : locacoes) {
            Cliente cliente = clientes.get(l.cliente);
            Veiculo veiculo = veiculos.get(l.veiculo);
            System.out.println("\nLocação: " + l.id + " | Situação: " + l.situacao
                    + "\nCliente: " + (cliente == null ? "cadastro indisponível" : cliente.getNomePessoa() + " (" + cliente.getDocumentoIdentificacao() + ")")
                    + " | Veículo: " + (veiculo == null ? "cadastro indisponível" : veiculo.getPlaca() + " - " + veiculo.getModelo())
                    + "\nRetirada: " + l.retirada + " | Devolução prevista: " + l.devolucaoPrevista
                    + " | Devolução efetiva: " + (l.devolucaoReal == null ? "pendente" : l.devolucaoReal)
                    + "\nDiária contratada: " + (l.tarifaContratada == null ? "não registrada" : "R$ " + l.tarifaContratada)
                    + " | Valor previsto: R$ " + l.valorPrevisto + (l.valorFinal == null ? "" : " | Valor final: R$ " + l.valorFinal)
                    + (atraso ? " | Dias em atraso: " + ChronoUnit.DAYS.between(l.devolucaoPrevista, LocalDate.now()) : ""));
        }
    }

    private void mostrarPagamentos() {
        List<Pagamento> pagamentos = service.pagamentosPendentes();
        if (pagamentos.isEmpty()) { System.out.println("Nenhum pagamento pendente registrado."); return; }
        for (Pagamento p : pagamentos) System.out.println("\nPagamento: " + p.getIdPagamento() + " | Locação: " + p.getIdLocacao()
                + " | Valor: R$ " + p.getValor().toPlainString() + " | Forma: " + p.getFormaPagamento());
    }

    private String ler(String mensagem) {
        System.out.print(mensagem);
        if (!entrada.hasNextLine()) {
            throw new IllegalStateException("Fim da entrada");
        }
        return entrada.nextLine().trim();
    }
}
