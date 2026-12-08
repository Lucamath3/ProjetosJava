package br.uema.locadora.Services;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.Collectors;

import br.uema.locadora.Enums.Situacao;
import br.uema.locadora.Enums.SituacaoLocacao;
import br.uema.locadora.Enums.SituacaoPagamento;
import br.uema.locadora.Model.Pessoa.Cliente;
import br.uema.locadora.Model.Utils.Pagamento;
import br.uema.locadora.Model.Utils.ResumoLocacao;
import br.uema.locadora.Model.Veiculo.Veiculo;
import br.uema.locadora.Repository.LocacaoRepository;

/** Reúne consultas de clientes, veículos, locações e pagamentos. */
public class RelatorioService {
    private final ClienteService clientes;
    private final VeiculoService veiculos;
    private final PagamentoService pagamentos;
    private final LocacaoRepository locacoes;

    public RelatorioService(ClienteService clientes, VeiculoService veiculos, 
            PagamentoService pagamentos, LocacaoRepository locacoes) {
        this.clientes = clientes;
        this.veiculos = veiculos;
        this.pagamentos = pagamentos;
        this.locacoes = locacoes;
    }

    public List<Cliente> clientes() { return clientes.listarClientes(); }
    public List<Veiculo> veiculos() { return veiculos.listar(); }
    public List<Veiculo> veiculosPorSituacao(Situacao situacao) {
        return veiculos.listar().stream()
                .filter(v -> v.getSituacaoVeiculo() == situacao)
                .collect(Collectors.toList());
    }
    public List<ResumoLocacao> locacoesDoCliente(String documento) {
        Cliente cliente = clientes.consultarClientePorDocumento(documento)
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado."));
        return locacoes.listar().stream()
                .filter(l -> l.cliente.equals(cliente.getIdPessoa()))
                .collect(Collectors.toList());
    }
    public List<ResumoLocacao> locacoesDoVeiculo(String placa) {
        Veiculo veiculo = veiculos.consultar(placa)
                .orElseThrow(() -> new IllegalArgumentException("Veículo não encontrado."));
        return locacoes.listar().stream()
                .filter(l -> l.veiculo.equals(veiculo.getIdVeiculo()))
                .collect(Collectors.toList());
    }
    public List<ResumoLocacao> locacoesEmAtraso(LocalDate data) {
        return locacoes.listar().stream()
                .filter(l -> l.situacao == SituacaoLocacao.ATIVA && l.devolucaoPrevista.isBefore(data))
                .collect(Collectors.toList());
    }
    public List<Pagamento> pagamentosPendentes() {
        return pagamentos.listar().stream()
                .filter(p -> p.getSituacao() == SituacaoPagamento.PENDENTE)
                .collect(Collectors.toList());
    }
}
