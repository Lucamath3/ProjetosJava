package br.uema.locadora.Model.Utils;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

import br.uema.locadora.Model.Pessoa.Cliente;
import br.uema.locadora.Model.Pessoa.Funcionario;
import br.uema.locadora.Model.Veiculo.Veiculo;

public class Locadora implements Serializable {
    private final Frota frota = new Frota();
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Funcionario> funcionarios = new ArrayList<>();
    private final List<Locacao> locacoes = new ArrayList<>();
    private final List<Vistoria> vistorias = new ArrayList<>();
    private final List<Pagamento> pagamentos = new ArrayList<>();

    public void adicionarCliente(Cliente cliente) {
        adicionar(clientes, cliente);
    }

    public boolean removerCliente(Cliente cliente) {
        return clientes.remove(cliente);
    }

    public void adicionarFuncionario(Funcionario funcionario) {
        adicionar(funcionarios, funcionario);
    }

    public boolean removerFuncionario(Funcionario funcionario) {
        return funcionarios.remove(funcionario);
    }

    public Locacao realizarLocacao(Cliente cliente, Veiculo veiculo, Funcionario funcionario,
            LocalDate dataRetirada, LocalDate dataDevolucaoPrevista) {
        if (!clientes.contains(cliente) || !funcionarios.contains(funcionario)
                || veiculo == null || frota.buscarVeiculo(veiculo.getIdVeiculo()) != veiculo) {
            throw new IllegalArgumentException("Cliente, funcionário e veículo devem estar cadastrados na locadora.");
        }
        Locacao locacao = new Locacao(cliente, veiculo, funcionario, dataRetirada, dataDevolucaoPrevista);
        locacoes.add(locacao);
        return locacao;
    }

    public void registrarVistoria(Vistoria vistoria) {
        Objects.requireNonNull(vistoria, "A vistoria é obrigatória.");
        if (!locacoes.contains(vistoria.getLocacao())) {
            throw new IllegalArgumentException("A locação da vistoria não pertence à locadora.");
        }
        adicionar(vistorias, vistoria);
    }

    public void registrarPagamento(Pagamento pagamento) {
        Objects.requireNonNull(pagamento, "O pagamento é obrigatório.");
        if (!locacoes.contains(pagamento.getLocacao())) {
            throw new IllegalArgumentException("A locação do pagamento não pertence à locadora.");
        }
        adicionar(pagamentos, pagamento);
    }

    private static <T> void adicionar(List<T> lista, T entidade) {
        Objects.requireNonNull(entidade, "A entidade é obrigatória.");
        if (lista.contains(entidade))
            throw new IllegalArgumentException("A entidade já está cadastrada.");
        lista.add(entidade);
    }

    public Frota getFrota() {
        return frota;
    }

    public List<Cliente> getClientes() {
        return Collections.unmodifiableList(clientes);
    }

    public List<Funcionario> getFuncionarios() {
        return Collections.unmodifiableList(funcionarios);
    }

    public List<Locacao> getLocacoes() {
        return Collections.unmodifiableList(locacoes);
    }

    public List<Vistoria> getVistorias() {
        return Collections.unmodifiableList(vistorias);
    }

    public List<Pagamento> getPagamentos() {
        return Collections.unmodifiableList(pagamentos);
    }
}
