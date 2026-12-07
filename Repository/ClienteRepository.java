package br.uema.locadora.Repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import br.uema.locadora.Enums.SituacaoCadastro;
import br.uema.locadora.Interfaces.Repositorio;
import br.uema.locadora.Model.Pessoa.Cliente;
import br.uema.locadora.Model.Pessoa.ClientePessoaFisica;
import br.uema.locadora.Model.Pessoa.ClientePessoaJuridica;
import br.uema.locadora.Model.Utils.Arquivo;

/** Persiste uma linha por cliente em um arquivo para cada tipo de pessoa. */
public class ClienteRepository implements Repositorio<Cliente, UUID> {
    private final Path base;

    public ClienteRepository() {
        this(Path.of("."));
    }

    public ClienteRepository(Path base) {
        this.base = Objects.requireNonNull(base, "Diretório obrigatório");
    }

    public boolean cadastrarClientePessoaFisica(ClientePessoaFisica cliente) {
        return salvar(cliente);
    }

    public boolean cadastrarClientePessoaJuridica(ClientePessoaJuridica cliente) {
        return salvar(cliente);
    }

    @Override
    public boolean salvar(Cliente cliente) {
        if (buscarPorId(cliente.getIdPessoa()).isPresent() || documentoEmUso(cliente))
            return false;
        List<Cliente> clientes = lerArquivo(caminho(cliente), cliente instanceof ClientePessoaFisica);
        clientes.add(cliente);
        gravarClientes(caminho(cliente), clientes);
        return true;
    }

    @Override
    public Optional<Cliente> buscarPorId(UUID id) {
        Objects.requireNonNull(id, "ID obrigatório");
        return listarTodos().stream().filter(cliente -> cliente.getIdPessoa().equals(id)).findFirst();
    }

    public Optional<Cliente> buscarPorDocumento(String documento) {
        String normalizado = normalizarDocumento(Objects.requireNonNull(documento, "Documento obrigatório"));
        return listarTodos().stream()
                .filter(cliente -> normalizarDocumento(cliente.getDocumentoIdentificacao()).equals(normalizado))
                .findFirst();
    }

    @Override
    public List<Cliente> listarTodos() {
        migrarArquivosAntigos(true);
        migrarArquivosAntigos(false);
        List<Cliente> clientes = lerArquivo(caminho(true), true);
        clientes.addAll(lerArquivo(caminho(false), false));
        return clientes;
    }

    @Override
    public boolean atualizar(Cliente cliente) {
        Optional<Cliente> existente = buscarPorId(cliente.getIdPessoa());
        if (existente.isEmpty() || existente.get().getClass() != cliente.getClass() || documentoEmUso(cliente))
            return false;
        Path arquivo = caminho(cliente);
        List<Cliente> clientes = lerArquivo(arquivo, cliente instanceof ClientePessoaFisica);
        for (int i = 0; i < clientes.size(); i++) {
            if (clientes.get(i).getIdPessoa().equals(cliente.getIdPessoa())) {
                clientes.set(i, cliente);
                gravarClientes(arquivo, clientes);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean remover(UUID id) {
        Optional<Cliente> existente = buscarPorId(id);
        if (existente.isEmpty())
            return false;
        Cliente cliente = existente.get();
        if (new LocacaoRepository(base).possuiLocacaoCliente(id)) {
            cliente.setSituacaoCadastro(SituacaoCadastro.INATIVO);
            return atualizar(cliente);
        }
        Path arquivo = caminho(cliente);
        List<Cliente> clientes = lerArquivo(arquivo, cliente instanceof ClientePessoaFisica);
        if (!clientes.removeIf(item -> item.getIdPessoa().equals(id)))
            return false;
        gravarClientes(arquivo, clientes);
        return true;
    }

    private boolean documentoEmUso(Cliente cliente) {
        String documento = normalizarDocumento(cliente.getDocumentoIdentificacao());
        return listarTodos().stream().anyMatch(outro -> outro.getClass() == cliente.getClass()
                && !outro.getIdPessoa().equals(cliente.getIdPessoa())
                && normalizarDocumento(outro.getDocumentoIdentificacao()).equals(documento));
    }

    private Path caminho(Cliente cliente) {
        return caminho(cliente instanceof ClientePessoaFisica);
    }

    private Path caminho(boolean pessoaFisica) {
        return base.resolve(pessoaFisica ? "db/clientes_pessoa_fisica.csv" : "db/clientes_pessoa_juridica.csv");
    }

    /** Incorpora os arquivos antigos e guarda os originais para recuperação. */
    private void migrarArquivosAntigos(boolean pessoaFisica) {
        String nome = pessoaFisica ? "ClientePessoaFisica" : "ClientePessoaJuridica";
        Path diretorio = base.resolve("db").resolve(nome);
        if (Files.notExists(diretorio))
            return;
        try {
            List<Path> antigos;
            try (Stream<Path> fluxo = Files.list(diretorio)) {
                antigos = fluxo.filter(Files::isRegularFile).sorted().collect(Collectors.toList());
            }
            if (antigos.isEmpty())
                return;
            List<Cliente> clientes = lerArquivo(caminho(pessoaFisica), pessoaFisica);
            for (Path antigo : antigos) {
                List<String> linhas = Arquivo.lerLinhas(antigo.toString());
                if (linhas.size() != 1)
                    throw new IllegalStateException("Cadastro antigo inválido em: " + antigo);
                Cliente migrado = lerCliente(linhas.get(0), pessoaFisica, antigo);
                if (!antigo.getFileName().toString().equals(migrado.getIdPessoa().toString())) {
                    throw new IllegalStateException("ID não corresponde ao arquivo: " + antigo);
                }
                Optional<Cliente> existente = clientes.stream()
                        .filter(c -> c.getIdPessoa().equals(migrado.getIdPessoa())).findFirst();
                if (existente.isPresent()) {
                    if (!existente.get().toCSV().equals(migrado.toCSV())) {
                        throw new IllegalStateException(
                                "Cadastro antigo conflita com o arquivo consolidado: " + antigo);
                    }
                } else {
                    clientes.add(migrado);
                }
            }
            gravarClientes(caminho(pessoaFisica), clientes);
            Path backup = base.resolve("db").resolve("backup_" + nome + "_" + UUID.randomUUID());
            Files.move(diretorio, backup);
        } catch (IOException erro) {
            throw new UncheckedIOException("Erro ao migrar cadastros em: " + diretorio, erro);
        }
    }

    private List<Cliente> lerArquivo(Path arquivo, boolean pessoaFisica) {
        List<Cliente> clientes = new ArrayList<>();
        for (String linha : Arquivo.lerLinhas(arquivo.toString())) {
            clientes.add(lerCliente(linha, pessoaFisica, arquivo));
        }
        return clientes;
    }

    private Cliente lerCliente(String linha, boolean pessoaFisica, Path arquivo) {
        try {
            String[] campos = linha.split(";", -1);
            if (campos.length != 10)
                throw new IllegalArgumentException("Quantidade de campos inválida");
            UUID id = UUID.fromString(campos[0]);
            Cliente cliente = pessoaFisica
                    ? new ClientePessoaFisica(id, campos[7], campos[8], LocalDate.parse(campos[9]))
                    : new ClientePessoaJuridica(id, campos[7], campos[8], campos[9]);
            cliente.setNomePessoa(campos[1]);
            cliente.setTelefone(campos[2]);
            cliente.setEmail(campos[3]);
            cliente.setEndereco(campos[4]);
            cliente.setDataCadastro(LocalDate.parse(campos[5]));
            cliente.setSituacaoCadastro(SituacaoCadastro.valueOf(campos[6]));
            return cliente;
        } catch (RuntimeException erro) {
            throw new IllegalStateException("Cadastro inválido em: " + arquivo, erro);
        }
    }

    private void gravarClientes(Path arquivo, List<Cliente> clientes) {
        Path temporario = null;
        try {
            Files.createDirectories(arquivo.getParent());
            temporario = Files.createTempFile(arquivo.getParent(), ".clientes-", ".tmp");
            List<String> linhas = clientes.stream().map(Cliente::toCSV).collect(Collectors.toList());
            Files.write(temporario, linhas, StandardCharsets.UTF_8);
            try {
                Files.move(temporario, arquivo, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException erro) {
                Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException erro) {
            throw new UncheckedIOException("Erro ao gravar clientes em: " + arquivo, erro);
        } finally {
            if (temporario != null) {
                try {
                    Files.deleteIfExists(temporario);
                } catch (IOException erro) {
                    throw new UncheckedIOException("Erro ao remover arquivo temporário", erro);
                }
            }
        }
    }

    private String normalizarDocumento(String documento) {
        return documento.replace(".", "").replace("/", "").replace("-", "");
    }
}
