package br.uema.locadora.Repository;

import java.io.IOException;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.UUID;
import java.util.Optional;
import java.math.BigDecimal;
import java.math.RoundingMode;

import br.uema.locadora.Enums.Situacao;
import br.uema.locadora.Enums.SituacaoLocacao;
import br.uema.locadora.Enums.TipoItemVistoria;
import br.uema.locadora.Model.Utils.Arquivo;
import br.uema.locadora.Model.Utils.AvaliacaoVistoria;
import br.uema.locadora.Model.Utils.Locacao;
import br.uema.locadora.Model.Utils.Vistoria;
import br.uema.locadora.Model.Utils.ResumoLocacao;
import br.uema.locadora.Model.Utils.CustoAdicional;
import br.uema.locadora.Model.Veiculo.Veiculo;

/** Armazena cada locação e suas vistorias em uma única linha. */
public class LocacaoRepository {
    private final Path arquivo;

    public LocacaoRepository() { this(Path.of(".")); }
    public LocacaoRepository(Path base) { arquivo = base.resolve("db/locacoes.csv"); }

    public boolean possuiLocacaoCliente(UUID id) { return listar().stream().anyMatch(l -> l.cliente.equals(id)); }
    public boolean possuiLocacaoFuncionario(UUID id) { return listar().stream().anyMatch(l -> l.funcionario.equals(id)); }
    public boolean possuiLocacaoVeiculo(UUID id) { return listar().stream().anyMatch(l -> l.veiculo.equals(id)); }

    public List<ResumoLocacao> listar() {
        List<ResumoLocacao> locacoes = new ArrayList<>();
        for (String linha : Arquivo.lerLinhas(arquivo.toString())) {
            try {
                String[] c = campos(linha);
                locacoes.add(new ResumoLocacao(UUID.fromString(c[0]), UUID.fromString(c[1]), UUID.fromString(c[2]),
                        UUID.fromString(c[3]), LocalDate.parse(c[4]), LocalDate.parse(c[5]),
                        c.length >= 29 ? LocalDate.parse(c[17]) : null, SituacaoLocacao.valueOf(c[8]),
                        new BigDecimal(c[7]).setScale(2, RoundingMode.HALF_UP),
                        c.length >= 29 ? new BigDecimal(c[28]).setScale(2, RoundingMode.HALF_UP) : null,
                        c.length == 18 ? new BigDecimal(c[17]) : c.length == 34 && !c[33].isEmpty() ? new BigDecimal(c[33]) : null));
            } catch (RuntimeException erro) {
                throw new IllegalStateException("Locação inválida em: " + arquivo, erro);
            }
        }
        return locacoes;
    }

    public Optional<BigDecimal> buscarValorFinal(UUID idLocacao) {
        for (String linha : Arquivo.lerLinhas(arquivo.toString())) {
            String[] c = campos(linha);
            if (c[0].equals(idLocacao.toString())) {
                if (!c[8].equals("FINALIZADA") || c.length < 29)
                    throw new IllegalStateException("A locação precisa estar finalizada para registrar o pagamento.");
                try { 
                    return Optional.of(new BigDecimal(c[28]).setScale(2, RoundingMode.HALF_UP)); 
                }
                catch (NumberFormatException erro) {
                     throw new IllegalStateException("Valor final inválido na locação.", erro); 
                }
            }
        }
        return Optional.empty();
    }

    public void salvar(Locacao locacao, Vistoria vistoria, double quilometragemInicial) {
        List<String> linhas = Arquivo.lerLinhas(arquivo.toString());
        for (String linha : linhas) {
            String[] c = campos(linha);
            if (c[0].equals(locacao.getIdLocacao().toString()))
                throw new IllegalStateException("O identificador da locação já está cadastrado.");
            if (c[3].equals(locacao.getVeiculo().getIdVeiculo().toString()) && c[8].equals("ATIVA"))
                throw new IllegalStateException("O veículo já possui uma locação ativa.");
        }
        if (vistoria.getItens().size() != 6) {
            throw new IllegalArgumentException("A vistoria inicial deve ter seis itens.");
        }
        List<String> c = new ArrayList<>(List.of(locacao.getIdLocacao().toString(), locacao.getCliente().getIdPessoa().toString(),
                locacao.getFuncionario().getIdPessoa().toString(), locacao.getVeiculo().getIdVeiculo().toString(),
                locacao.getDataRetirada().toString(), locacao.getDataDevolucaoPrevista().toString(),
                Double.toString(quilometragemInicial), Double.toString(locacao.getValorTotal()), locacao.getSituacao().name(),
                vistoria.getIdVistoria().toString(), codificar(vistoria.getObservacao())));
        vistoria.getItens().forEach(item -> c.add(item.getCondicao()));
        c.add(Double.toString(locacao.getTarifaContratada()));
        linhas.add(String.join(";", c));
        gravar(linhas);
    }

    public double registrarDevolucao(UUID idVeiculo, LocalDate data, double quilometragem, AvaliacaoVistoria avaliacao,
            double custosAdicionais, Situacao situacaoFinal) {
        if (!Double.isFinite(custosAdicionais) || custosAdicionais < 0)
            throw new IllegalArgumentException("Os custos adicionais devem ser um valor não negativo.");
        List<CustoAdicional> custos = new ArrayList<>();
        if (custosAdicionais > 0) {
            custos.add(new CustoAdicional("Outras despesas", BigDecimal.valueOf(custosAdicionais)));
        }
        return registrarDevolucao(idVeiculo, data, quilometragem, avaliacao, custos, situacaoFinal);
    }

    public double registrarDevolucao(UUID idVeiculo, LocalDate data, double quilometragem, AvaliacaoVistoria avaliacao,
            List<CustoAdicional> custos, Situacao situacaoFinal) {
        if (custos == null || custos.stream().anyMatch(java.util.Objects::isNull)) 
            throw new IllegalArgumentException("Custos adicionais inválidos.");

        BigDecimal somaCustos = custos.stream().map(CustoAdicional::getValor).reduce(BigDecimal.ZERO, BigDecimal::add);
        double custosAdicionais = somaCustos.doubleValue();
        if (!Double.isFinite(custosAdicionais)) 
            throw new IllegalArgumentException("Custos adicionais inválidos.");
        if (situacaoFinal != Situacao.DISPONIVEL && situacaoFinal != Situacao.MANUTENCAO)
            throw new IllegalArgumentException("A situação após a devolução deve ser DISPONIVEL ou MANUTENCAO.");
        List<String> linhas = Arquivo.lerLinhas(arquivo.toString());
        for (int i = 0; i < linhas.size(); i++) {
            String[] c = campos(linhas.get(i));
            if (!c[3].equals(idVeiculo.toString()) || !c[8].equals("ATIVA")) {
                continue;
            }
            LocalDate retirada = LocalDate.parse(c[4]);
            LocalDate prevista = LocalDate.parse(c[5]);
            double kmInicial = Double.parseDouble(c[6]);
            if (data == null || data.isBefore(retirada)) 
                throw new IllegalArgumentException("A devolução não pode ser anterior à retirada.");
            if (!Double.isFinite(quilometragem) || quilometragem < kmInicial)
                throw new IllegalArgumentException("A quilometragem final não pode ser menor que a inicial.");
            long diasPrevistos = Math.max(1, ChronoUnit.DAYS.between(retirada, prevista));
            long diasAtraso = Math.max(0, ChronoUnit.DAYS.between(prevista, data));
            double diaria = Double.parseDouble(c[7]) / diasPrevistos;
            double total = Double.parseDouble(c[7]) + diaria * diasAtraso * 1.20 + custosAdicionais;
            if (!Double.isFinite(total)) {
                throw new IllegalArgumentException("Valor final inválido.");
            }
            List<String> atualizada = new ArrayList<>(List.of(c));
            String tarifaContratada = c.length == 18 ? atualizada.remove(17) : "";
            while (atualizada.size() < 17) atualizada.add(""); // locações antigas sem itens individuais
            atualizada.set(8, "FINALIZADA");
            atualizada.add(data.toString());
            atualizada.add(Double.toString(quilometragem));
            atualizada.add(UUID.randomUUID().toString());
            atualizada.addAll(avaliacao.getAvaliacoes());
            atualizada.add(codificar(avaliacao.getObservacao()));
            atualizada.add(codificar(avaliacao.getDanos()));
            atualizada.add(Double.toString(total));
            atualizada.add(Double.toString(custosAdicionais));
            atualizada.add(situacaoFinal.name());
            atualizada.add(situacaoFinal.name());
            List<String> detalhes = new ArrayList<>();
            for (CustoAdicional custo : custos)
                detalhes.add(codificar(custo.getDescricao()) + ":" + custo.getValor().toPlainString());
            atualizada.add(String.join(",", detalhes));
            atualizada.add(tarifaContratada);
            linhas.set(i, String.join(";", atualizada));
            gravar(linhas);
            return total;
        }
        throw new IllegalStateException("Não há locação ativa para este veículo.");
    }

    public void aplicarLocacaoAtiva(Veiculo veiculo) {
        for (String linha : Arquivo.lerLinhas(arquivo.toString())) {
            String[] c = campos(linha);
            if (!c[3].equals(veiculo.getIdVeiculo().toString())) {
                continue;
            }
            try {
                if (c[8].equals("FINALIZADA") && c.length >= 29) {
                    veiculo.setAtualizarQuilometragem(Math.max(veiculo.getQuilometragem(), Double.parseDouble(c[18])));
                    if (c.length >= 32) {
                        veiculo.setAlterarSituacao(Situacao.valueOf(c[31]));
                    }
                }
                if (c[8].equals("ATIVA")) {
                    double km = Double.parseDouble(c[6]);
                    if (!Double.isFinite(km) || km < 0) {
                        throw new IllegalArgumentException();
                    }
                    veiculo.setAtualizarQuilometragem(km);
                    veiculo.setAlterarSituacao(Situacao.LOCADO);
                }
            } catch (IllegalArgumentException erro) {
                throw new IllegalStateException("Locação inválida em: " + arquivo, erro);
            }
        }
    }

    public List<String> listarVistorias(UUID idVeiculo) {
        List<String> resultado = new ArrayList<>();
        for (String linha : Arquivo.lerLinhas(arquivo.toString())) {
            String[] c = campos(linha);
            if (!c[3].equals(idVeiculo.toString())) {
                continue;
            }
            resultado.add("Locação: " + c[0] + " | Retirada: " + c[4] + "\n" + descrever(c, 11)
                    + "Observações: " + decodificar(c[10]));
            if (c.length >= 29) resultado.add("Devolução: " + c[17] + "\n" + descrever(c, 20)
                    + "Observações: " + decodificar(c[26]) + "\nDanos: " + decodificar(c[27])
                    + (c.length >= 32 ? "\nCustos adicionais: R$ " + c[29] + "\nSituação na devolução: " + c[30] : "")
                    + (c.length >= 33 ? descreverCustos(c[32]) : ""));
        }
        return resultado;
    }

    private String descrever(String[] c, int inicio) {
        if (c.length < inicio + 6 || c[inicio].isEmpty()) {
            return "Itens individuais não registrados.\n";
        }
        StringBuilder texto = new StringBuilder();
        for (TipoItemVistoria item : TipoItemVistoria.values()) texto.append(item.getDescricao()).append(": ")
                .append(c[inicio + item.ordinal()]).append(item == TipoItemVistoria.COMBUSTIVEL ? "%\n" : "\n");
        return texto.toString();
    }

    private String[] campos(String linha) {
        String[] c = linha.split(";", -1);
        if (c.length != 11 && c.length != 17 && c.length != 18 && c.length != 29 && c.length != 32 && c.length != 33 && c.length != 34)
            throw new IllegalStateException("Locação inválida em: " + arquivo);
        return c;
    }

    /** Atualiza a situação atual sem alterar a situação registrada na devolução. */
    public boolean atualizarSituacaoAtual(UUID idVeiculo, Situacao situacao) {
        List<String> linhas = Arquivo.lerLinhas(arquivo.toString());
        for (int i = linhas.size() - 1; i >= 0; i--) {
            String[] c = campos(linhas.get(i));
            if (!c[3].equals(idVeiculo.toString())) {
                continue;
            }
            if (!c[8].equals("FINALIZADA") || c.length < 32) {
                return false;
            }
            c[31] = situacao.name();
            linhas.set(i, String.join(";", c));
            gravar(linhas);
            return true;
        }
        return false;
    }

    private String descreverCustos(String campo) {
        if (campo.isEmpty()) {
            return "";
        }
        StringBuilder texto = new StringBuilder("\nDespesas:");
        for (String item : campo.split(",")) {
            String[] partes = item.split(":", -1);
            if (partes.length != 2) {
                throw new IllegalStateException("Despesa inválida em: " + arquivo);
            }
            texto.append("\n- ").append(decodificar(partes[0])).append(": R$ ").append(partes[1]);
        }
        return texto.toString();
    }

    /**
     * Codifica o texto em Base64 para preservar caracteres que poderiam ser
     * interpretados como separadores no arquivo de locações.
     *
     * @param valor texto a codificar; {@code null} é tratado como texto vazio
     * @return texto em UTF-8 codificado em Base64
     */
    private String codificar(String valor) {
        return Base64.getEncoder().encodeToString((valor == null ? "" : valor).getBytes(StandardCharsets.UTF_8));
    }

    private String decodificar(String valor) {
        try {
            return new String(Base64.getDecoder().decode(valor), StandardCharsets.UTF_8);
        } catch (IllegalArgumentException erro) {
            throw new IllegalStateException("Vistoria inválida em: " + arquivo, erro);
        }
    }

    private void gravar(List<String> linhas) {
        Path temporario = null;
        try {
            Path diretorio = arquivo.toAbsolutePath().getParent();
            Files.createDirectories(diretorio);
            temporario = Files.createTempFile(diretorio, ".locacoes-", ".tmp");
            Files.write(temporario, linhas, StandardCharsets.UTF_8);
            try {
                Files.move(temporario, arquivo, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
            } catch (AtomicMoveNotSupportedException erro) {
                Files.move(temporario, arquivo, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException erro) {
            throw new UncheckedIOException("Erro ao registrar locação", erro);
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
}
