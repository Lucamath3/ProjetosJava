package br.uema.locadora.Repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import br.uema.locadora.Enums.FormaPagamento;
import br.uema.locadora.Enums.SituacaoPagamento;
import br.uema.locadora.Model.Utils.Arquivo;
import br.uema.locadora.Model.Utils.Pagamento;

/** Persiste e consulta pagamentos de locações. */
public class PagamentoRepository {
    private final Path arquivo;

    public PagamentoRepository() {
        this(Path.of("."));
    }

    public PagamentoRepository(Path base) {
        arquivo = base.resolve("db/pagamentos.csv");
    }

    public Optional<Pagamento> buscarPorLocacao(UUID idLocacao) {
        return listar().stream().filter(p -> p.getIdLocacao().equals(idLocacao)).findFirst();
    }

    public List<Pagamento> listar() {
        List<Pagamento> pagamentos = new ArrayList<>();
        for (String linha : Arquivo.lerLinhas(arquivo.toString())) {
            try {
                String[] c = linha.split(";", -1);
                if (c.length != 6)
                    throw new IllegalArgumentException("Quantidade de campos inválida");
                pagamentos.add(new Pagamento(UUID.fromString(c[0]), UUID.fromString(c[1]), new BigDecimal(c[2]),
                        FormaPagamento.valueOf(c[3]), c[4].isEmpty() ? null : LocalDate.parse(c[4]),
                        SituacaoPagamento.valueOf(c[5])));
            } catch (RuntimeException erro) {
                throw new IllegalStateException("Pagamento inválido em: " + arquivo, erro);
            }
        }
        return pagamentos;
    }

    public boolean salvar(Pagamento pagamento) {
        List<Pagamento> pagamentos = listar();
        if (pagamentos.stream().anyMatch(p -> p.getIdLocacao().equals(pagamento.getIdLocacao())
                || p.getIdPagamento().equals(pagamento.getIdPagamento())))
            return false;
        pagamentos.add(pagamento);
        gravar(pagamentos);
        return true;
    }

    public boolean atualizar(Pagamento pagamento) {
        List<Pagamento> pagamentos = listar();
        for (int i = 0; i < pagamentos.size(); i++) {
            Pagamento anterior = pagamentos.get(i);
            if (anterior.getIdPagamento().equals(pagamento.getIdPagamento())) {
                if (!anterior.getIdLocacao().equals(pagamento.getIdLocacao())
                        || anterior.getValor().compareTo(pagamento.getValor()) != 0
                        || anterior.getFormaPagamento() != pagamento.getFormaPagamento()
                        || anterior.getSituacao() != SituacaoPagamento.PENDENTE
                        || pagamento.getSituacao() != SituacaoPagamento.QUITADO)
                    return false;
                pagamentos.set(i, pagamento);
                gravar(pagamentos);
                return true;
            }
        }
        return false;
    }

    private void gravar(List<Pagamento> pagamentos) {
        List<String> linhas = new ArrayList<>();
        for (Pagamento p : pagamentos)
            linhas.add(String.join(";", p.getIdPagamento().toString(),
                    p.getIdLocacao().toString(), p.getValor().toPlainString(), p.getFormaPagamento().name(),
                    p.getDataPagamento() == null ? "" : p.getDataPagamento().toString(), p.getSituacao().name()));
        Path temp = null;
        try {
            Path diretorio = arquivo.toAbsolutePath().getParent();
            Files.createDirectories(diretorio);
            temp = Files.createTempFile(diretorio, ".pagamentos-", ".tmp");
            Files.write(temp, linhas, StandardCharsets.UTF_8);
            try {
                Files.move(temp, arquivo, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException erro) {
                Files.move(temp, arquivo, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException erro) {
            throw new UncheckedIOException("Erro ao gravar pagamentos", erro);
        } finally {
            if (temp != null)
                try {
                    Files.deleteIfExists(temp);
                } catch (IOException erro) {
                    throw new UncheckedIOException(erro);
                }
        }
    }
}
