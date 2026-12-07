package br.uema.locadora.Services;

import java.time.LocalDate;
import java.util.Objects;
import java.util.List;

import br.uema.locadora.Enums.SituacaoCadastro;
import br.uema.locadora.Enums.Situacao;
import br.uema.locadora.Enums.TipoVistoria;
import br.uema.locadora.Model.Pessoa.Cliente;
import br.uema.locadora.Model.Pessoa.Funcionario;
import br.uema.locadora.Model.Utils.Locacao;
import br.uema.locadora.Model.Utils.AvaliacaoVistoria;
import br.uema.locadora.Model.Utils.CustoAdicional;
import br.uema.locadora.Model.Utils.Vistoria;
import br.uema.locadora.Model.Veiculo.Veiculo;
import br.uema.locadora.Repository.LocacaoRepository;

public class LocacaoService {
    private final ClienteService clientes;
    private final FuncionarioService funcionarios;
    private final VeiculoService veiculos;
    private final LocacaoRepository locacoes;

    public LocacaoService(ClienteService clientes, FuncionarioService funcionarios, VeiculoService veiculos, LocacaoRepository locacoes) {
        this.clientes = Objects.requireNonNull(clientes);
        this.funcionarios = Objects.requireNonNull(funcionarios);
        this.veiculos = Objects.requireNonNull(veiculos);
        this.locacoes = Objects.requireNonNull(locacoes);
    }

    public Locacao realizar(String documento, String cpfFuncionario, String placa, LocalDate retirada,
            LocalDate devolucaoPrevista, double quilometragem, AvaliacaoVistoria avaliacao) {
        Cliente cliente = clientes.consultarClientePorDocumento(documento)
                .orElseThrow(() -> new IllegalArgumentException("Cliente não encontrado."));
        if (cliente.getSituacaoCadastro() != SituacaoCadastro.ATIVO)
            throw new IllegalArgumentException("O cliente está inativo.");
        Funcionario funcionario = funcionarios.consultar(cpfFuncionario)
                .orElseThrow(() -> new IllegalArgumentException("Funcionário não encontrado."));
        if (funcionario.getSituacaoCadastro() != SituacaoCadastro.ATIVO)
            throw new IllegalArgumentException("O funcionário está inativo.");
        Veiculo veiculo = veiculos.consultar(placa)
                .orElseThrow(() -> new IllegalArgumentException("Veículo não encontrado."));
        if (retirada == null || devolucaoPrevista == null || devolucaoPrevista.isBefore(retirada))
            throw new IllegalArgumentException("Datas de locação inválidas.");
        if (!Double.isFinite(quilometragem) || quilometragem < veiculo.getQuilometragem())
            throw new IllegalArgumentException("A quilometragem inicial não pode ser menor que a registrada no veículo.");
        Objects.requireNonNull(avaliacao, "A vistoria inicial é obrigatória.");
        Locacao locacao = new Locacao(cliente, veiculo, funcionario, retirada, devolucaoPrevista);
        veiculo.setAtualizarQuilometragem(quilometragem);
        Vistoria vistoria = new Vistoria(locacao, funcionario, retirada, TipoVistoria.RETIRADA);
        avaliacao.preencher(vistoria);
        locacoes.salvar(locacao, vistoria, quilometragem);
        return locacao;
    }

    public double devolver(String placa, LocalDate data, double quilometragem, AvaliacaoVistoria avaliacao,
            double custosAdicionais, Situacao situacaoFinal) {
        Veiculo veiculo = veiculos.consultar(placa)
                .orElseThrow(() -> new IllegalArgumentException("Veículo não encontrado."));
        Objects.requireNonNull(avaliacao, "A vistoria de devolução é obrigatória.");
        return locacoes.registrarDevolucao(veiculo.getIdVeiculo(), data, quilometragem, avaliacao, custosAdicionais, situacaoFinal);
    }

    public double devolver(String placa, LocalDate data, double quilometragem, AvaliacaoVistoria avaliacao,
            List<CustoAdicional> custos, Situacao situacaoFinal) {
        Veiculo veiculo = veiculos.consultar(placa)
                .orElseThrow(() -> new IllegalArgumentException("Veículo não encontrado."));
        Objects.requireNonNull(avaliacao, "A vistoria de devolução é obrigatória.");
        return locacoes.registrarDevolucao(veiculo.getIdVeiculo(), data, quilometragem, avaliacao, custos, situacaoFinal);
    }

    public java.util.List<String> listarVistorias(String placa) {
        Veiculo veiculo = veiculos.consultar(placa)
                .orElseThrow(() -> new IllegalArgumentException("Veículo não encontrado."));
        return locacoes.listarVistorias(veiculo.getIdVeiculo());
    }
}
