package br.uema.locadora.Repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;

import br.uema.locadora.Enums.CargoFuncionario;
import br.uema.locadora.Enums.SituacaoCadastro;
import br.uema.locadora.Interfaces.Repositorio;
import br.uema.locadora.Model.Pessoa.Funcionario;
import br.uema.locadora.Model.Utils.Arquivo;

/** Persiste e consulta cadastros de funcionários. */
public class FuncionarioRepository implements Repositorio<Funcionario, UUID> {
    private final Path arquivo;
    private final Path base;

    public FuncionarioRepository() {
        this(Path.of("."));
    }

    public FuncionarioRepository(Path base) {
        this.base = base;
        this.arquivo = base.resolve("db/funcionarios.csv");
    }

    public Optional<Funcionario> buscarPorCPF(String cpf) {
        String numero = normalizarCPF(cpf);
        return listarTodos().stream().filter(f -> f.getCPF() != null && normalizarCPF(f.getCPF()).equals(numero))
                .findFirst();
    }

    @Override
    public boolean salvar(Funcionario funcionario) {
        if (buscarPorId(funcionario.getIdPessoa()).isPresent() 
                || buscarPorCPF(funcionario.getCPF()).isPresent()
                || listarTodos().stream().anyMatch(
                    f -> f.getMatricula().trim().equalsIgnoreCase(funcionario.getMatricula().trim())))
            return false;
        List<Funcionario> funcionarios = listarTodos();
        funcionarios.add(funcionario);
        gravar(funcionarios);
        return true;
    }

    @Override
    public Optional<Funcionario> buscarPorId(UUID id) {
        return listarTodos().stream().filter(f -> f.getIdPessoa().equals(id)).findFirst();
    }

    @Override
    public List<Funcionario> listarTodos() {
        List<Funcionario> funcionarios = new ArrayList<>();
        for (String linha : Arquivo.lerLinhas(arquivo.toString())) {
            try {
                String[] campos = linha.split(";", -1);
                if (campos.length != 8 && campos.length != 9 && campos.length != 10)
                    throw new IllegalArgumentException("Quantidade de campos inválida");
                Funcionario f = new Funcionario(UUID.fromString(campos[0]), campos[5],
                        CargoFuncionario.valueOf(campos[6]), Double.valueOf(campos[7]));
                if (campos.length >= 9 && !campos[8].isBlank())
                    f.setCPF(campos[8]);
                if (campos.length == 10) {
                    f.setSituacaoCadastro(SituacaoCadastro.valueOf(campos[9]));
                }
                f.setNomePessoa(campos[1]);
                f.setTelefone(campos[2]);
                f.setEmail(campos[3]);
                f.setEndereco(campos[4]);
                funcionarios.add(f);
            } catch (RuntimeException erro) {
                throw new IllegalStateException("Cadastro inválido em: " + arquivo, erro);
            }
        }
        return funcionarios;
    }

    @Override
    public boolean atualizar(Funcionario funcionario) {
        List<Funcionario> funcionarios = listarTodos();
        if (funcionarios.stream().anyMatch(f -> !f.getIdPessoa().equals(funcionario.getIdPessoa())
                && (f.getMatricula().trim().equalsIgnoreCase(funcionario.getMatricula().trim())
                        || (f.getCPF() != null && funcionario.getCPF() != null
                                && normalizarCPF(f.getCPF()).equals(normalizarCPF(funcionario.getCPF()))))))
            return false;
        for (int i = 0; i < funcionarios.size(); i++) {
            if (funcionarios.get(i).getIdPessoa().equals(funcionario.getIdPessoa())) {
                funcionarios.set(i, funcionario);
                gravar(funcionarios);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean remover(UUID id) {
        Optional<Funcionario> existente = buscarPorId(id);
        if (existente.isEmpty()) {
            return false;
        }
        if (new LocacaoRepository(base).possuiLocacaoFuncionario(id)) {
            Funcionario funcionario = existente.get();
            funcionario.setSituacaoCadastro(SituacaoCadastro.INATIVO);
            return atualizar(funcionario);
        }
        List<Funcionario> funcionarios = listarTodos();
        if (!funcionarios.removeIf(f -> f.getIdPessoa().equals(id)))
            return false;
        gravar(funcionarios);
        return true;
    }

    private void gravar(List<Funcionario> funcionarios) {
        Path temporario = null;
        try {
            Files.createDirectories(arquivo.toAbsolutePath().getParent());
            temporario = Files.createTempFile(arquivo.toAbsolutePath().getParent(), ".funcionarios-", ".tmp");
            Files.write(temporario, funcionarios.stream().map(Funcionario::toCSV).collect(Collectors.toList()),
                    StandardCharsets.UTF_8);
            Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException erro) {
            throw new UncheckedIOException("Erro ao gravar funcionários", erro);
        } finally {
            if (temporario != null) {
                try {
                    Files.deleteIfExists(temporario);
                } catch (IOException erro) {
                    throw new UncheckedIOException(erro);
                }
            }
        }
    }

    private String normalizarCPF(String cpf) {
        return cpf.replace(".", "").replace("-", "");
    }
}
