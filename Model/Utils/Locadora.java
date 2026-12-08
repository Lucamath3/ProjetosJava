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
import br.uema.locadora.Enums.SituacaoLocacao;
import br.uema.locadora.Enums.SituacaoCadastro;

/** Representa os dados da locadora. */
public class Locadora implements Serializable {
    private final Frota frota = new Frota();
    private final List<Cliente> clientes = new ArrayList<>();
    private final List<Funcionario> funcionarios = new ArrayList<>();
    private final List<Locacao> locacoes = new ArrayList<>();
    private final List<Vistoria> vistorias = new ArrayList<>();
    private final List<Pagamento> pagamentos = new ArrayList<>();

    public void adicionarCliente(Cliente cliente) {
        Objects.requireNonNull(cliente, "O cliente é obrigatório.");
        String documento = normalizarDocumento(cliente.getDocumentoIdentificacao());
        if (clientes.stream().anyMatch(c -> c.getIdPessoa().equals(cliente.getIdPessoa())
                || normalizarDocumento(c.getDocumentoIdentificacao()).equals(documento)))
            throw new IllegalArgumentException("Cliente ou documento já cadastrado.");
        adicionar(clientes, cliente);
    }

    public boolean removerCliente(Cliente cliente) {
        if (cliente != null && clientes.contains(cliente)
                && locacoes.stream().anyMatch(l -> l.getCliente().getIdPessoa().equals(cliente.getIdPessoa()))) {
            cliente.setSituacaoCadastro(SituacaoCadastro.INATIVO);
            return true;
        }
        return clientes.remove(cliente);
    }

    public void adicionarFuncionario(Funcionario funcionario) {
        Objects.requireNonNull(funcionario, "O funcionário é obrigatório.");
        String matricula = Objects.requireNonNull(funcionario.getMatricula(), "A matrícula é obrigatória.").trim();
        if (matricula.isEmpty())
            throw new IllegalArgumentException("A matrícula é obrigatória.");
        if (funcionarios.stream().anyMatch(f -> f.getIdPessoa().equals(funcionario.getIdPessoa())
                || f.getMatricula().trim().equalsIgnoreCase(matricula)))
            throw new IllegalArgumentException("Funcionário ou matrícula já cadastrada.");
        adicionar(funcionarios, funcionario);
    }

    public boolean removerFuncionario(Funcionario funcionario) {
        if (funcionario != null && funcionarios.contains(funcionario) && locacoes.stream()
                .anyMatch(l -> l.getFuncionario().getIdPessoa().equals(funcionario.getIdPessoa()))) {
            funcionario.setSituacaoCadastro(SituacaoCadastro.INATIVO);
            return true;
        }
        return funcionarios.remove(funcionario);
    }

    public Locacao realizarLocacao(Cliente cliente, Veiculo veiculo, Funcionario funcionario,
            LocalDate dataRetirada, LocalDate dataDevolucaoPrevista) {
        if (!clientes.contains(cliente) || !funcionarios.contains(funcionario)
                || veiculo == null || frota.buscarVeiculo(veiculo.getPlaca()) != veiculo) {
            throw new IllegalArgumentException("Cliente, funcionário e veículo devem estar cadastrados na locadora.");
        }
        if (locacoes.stream().anyMatch(l -> frota.buscarVeiculo(l.getVeiculo().getPlaca()) == veiculo
                && l.getSituacao() == SituacaoLocacao.ATIVA))
            throw new IllegalStateException("O veículo já possui uma locação ativa.");
        if (cliente.getSituacaoCadastro() != SituacaoCadastro.ATIVO
                || funcionario.getSituacaoCadastro() != SituacaoCadastro.ATIVO)
            throw new IllegalStateException("Cliente e funcionário devem estar ativos.");
        Locacao locacao = new Locacao(cliente, veiculo, funcionario, dataRetirada, dataDevolucaoPrevista);
        locacoes.add(locacao);
        frota.registrarLocacao(locacao);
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

    private String normalizarDocumento(String documento) {
        return Objects.requireNonNull(documento, "Documento obrigatório.").replace(".", "").replace("/", "")
                .replace("-", "");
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
