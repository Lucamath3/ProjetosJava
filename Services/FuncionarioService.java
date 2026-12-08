package br.uema.locadora.Services;

import java.util.List;
import java.util.Optional;
import br.uema.locadora.Model.Pessoa.Funcionario;
import br.uema.locadora.Model.Utils.Validador;
import br.uema.locadora.Repository.FuncionarioRepository;

/** Coordena o cadastro e a consulta de funcionários. */
public class FuncionarioService {
    private final FuncionarioRepository repository;

    public FuncionarioService(FuncionarioRepository repository) { this.repository = java.util.Objects.requireNonNull(repository); }

    public boolean cadastrar(Funcionario funcionario) { return valido(funcionario) && repository.salvar(funcionario); }
    public boolean atualizar(Funcionario funcionario) { return valido(funcionario) && repository.atualizar(funcionario); }
    public Optional<Funcionario> consultar(String cpf) {
        if (!Validador.validarCPF(cpf)) {
            throw new IllegalArgumentException("CPF inválido.");
        }
        return repository.buscarPorCPF(cpf);
    }
    public List<Funcionario> listar() { return repository.listarTodos(); }
    public boolean remover(String cpf) {
        return consultar(cpf).map(f -> repository.remover(f.getIdPessoa())).orElse(false);
    }

    private boolean valido(Funcionario f) {
        return Validador.validarPessoa(f) && Validador.validarCPF(f.getCPF()) && f.getMatricula() != null && !f.getMatricula().isBlank()
                && !f.getMatricula().contains(";") && !f.getMatricula().contains("\n") && !f.getMatricula().contains("\r")
                && f.getCargoFuncionario() != null && f.getSalarioFuncionario() != null
                && Double.isFinite(f.getSalarioFuncionario()) && f.getSalarioFuncionario() >= 0;
    }
}
