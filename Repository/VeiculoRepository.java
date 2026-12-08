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

import br.uema.locadora.Enums.Situacao;
import br.uema.locadora.Enums.TipoCambio;
import br.uema.locadora.Enums.TipoPartida;
import br.uema.locadora.Interfaces.Repositorio;
import br.uema.locadora.Model.Utils.Arquivo;
import br.uema.locadora.Model.Veiculo.Automovel;
import br.uema.locadora.Model.Veiculo.Motocicleta;
import br.uema.locadora.Model.Veiculo.Utilitario;
import br.uema.locadora.Model.Veiculo.Veiculo;

/** Persiste e consulta os veículos da frota. */
public class VeiculoRepository implements Repositorio<Veiculo, UUID> {
    private final Path arquivo;
    private final Path base;

    public VeiculoRepository() { this(Path.of(".")); }
    public VeiculoRepository(Path base) { this.base = base; arquivo = base.resolve("db/veiculos.csv"); }

    public Optional<Veiculo> buscarPorPlaca(String placa) {
        String normalizada = normalizarPlaca(placa);
        return listarTodos().stream().filter(v -> normalizarPlaca(v.getPlaca()).equals(normalizada)).findFirst();
    }

    public boolean alterarSituacao(Veiculo veiculo, Situacao situacao) {
        if (new LocacaoRepository(base).atualizarSituacaoAtual(veiculo.getIdVeiculo(), situacao)) {
            return true;
        }
        veiculo.setAlterarSituacao(situacao);
        return atualizar(veiculo);
    }

    @Override
    public boolean salvar(Veiculo veiculo) {
        List<Veiculo> veiculos = listarTodos();
        if (veiculos.stream().anyMatch(v -> v.getIdVeiculo().equals(veiculo.getIdVeiculo())
                || normalizarPlaca(v.getPlaca()).equals(normalizarPlaca(veiculo.getPlaca())))) return false;
        veiculos.add(veiculo);
        gravar(veiculos);
        return true;
    }

    @Override
    public Optional<Veiculo> buscarPorId(UUID id) {
        return listarTodos().stream().filter(v -> v.getIdVeiculo().equals(id)).findFirst();
    }

    @Override
    public List<Veiculo> listarTodos() {
        List<Veiculo> veiculos = new ArrayList<>();
        for (String linha : Arquivo.lerLinhas(arquivo.toString())) {
            try {
                String[] c = linha.split(";", -1);
                if (c.length != 12) {
                    throw new IllegalArgumentException("Quantidade de campos inválida");
                }
                UUID id = UUID.fromString(c[0]);
                Veiculo v;
                switch (c[1]) {
                    case "AUTOMOVEL":
                        Automovel a = new Automovel(id);
                        a.setQuantidadePortaas(Integer.valueOf(c[9]));
                        a.setQuantidadePassageiros(Integer.valueOf(c[10]));
                        a.setTipoCambio(TipoCambio.valueOf(c[11]));
                        v = a;
                        break;
                    case "MOTOCICLETA":
                        Motocicleta m = new Motocicleta(id);
                        m.setCilindrada(Integer.valueOf(c[9]));
                        m.setTipoPartida(TipoPartida.valueOf(c[10]));
                        v = m;
                        break;
                    case "UTILITARIO":
                        Utilitario u = new Utilitario(id);
                        u.setCapacidadeCarga(Double.valueOf(c[9]));
                        u.setCapacidadeVolumeArmazenamento(Double.valueOf(c[10]));
                        v = u;
                        break;
                    default: throw new IllegalArgumentException("Categoria inválida");
                }
                v.setPlaca(c[2]); v.setMarca(c[3]); v.setModelo(c[4]); v.setAno(c[5]);
                v.setAtualizarQuilometragem(Double.parseDouble(c[6])); v.setValorDiaria(Double.valueOf(c[7]));
                v.setAlterarSituacao(Situacao.valueOf(c[8]));
                new LocacaoRepository(base).aplicarLocacaoAtiva(v);
                veiculos.add(v);
            } catch (RuntimeException erro) {
                throw new IllegalStateException("Cadastro de veículo inválido em: " + arquivo, erro);
            }
        }
        return veiculos;
    }

    @Override
    public boolean atualizar(Veiculo veiculo) {
        List<Veiculo> veiculos = listarTodos();
        if (veiculos.stream().anyMatch(v -> !v.getIdVeiculo().equals(veiculo.getIdVeiculo())
                && normalizarPlaca(v.getPlaca()).equals(normalizarPlaca(veiculo.getPlaca())))) return false;
        for (int i = 0; i < veiculos.size(); i++) {
            if (veiculos.get(i).getIdVeiculo().equals(veiculo.getIdVeiculo())) {
                veiculos.set(i, veiculo); gravar(veiculos); return true;
            }
        }
        return false;
    }

    @Override
    public boolean remover(UUID id) {
        if (new LocacaoRepository(base).possuiLocacaoVeiculo(id)) {
            Veiculo existente = buscarPorId(id).orElse(null);
            if (existente == null || existente.getSituacaoVeiculo() == Situacao.LOCADO) {
                return false;
            }
            return alterarSituacao(existente, Situacao.INATIVO);
        }
        List<Veiculo> veiculos = listarTodos();
        if (!veiculos.removeIf(v -> v.getIdVeiculo().equals(id))) {
            return false;
        }
        gravar(veiculos); return true;
    }

    private String linha(Veiculo v) {
        String tipo, extra1, extra2, extra3 = "";
        if (v instanceof Automovel) {
            Automovel a = (Automovel) v;
            tipo = "AUTOMOVEL"; extra1 = a.getQuantidadePortas().toString();
            extra2 = a.getQuantiadePassageiros().toString(); extra3 = a.getTipoCambio().name();
        } else if (v instanceof Motocicleta) {
            Motocicleta m = (Motocicleta) v;
            tipo = "MOTOCICLETA"; extra1 = m.getCilindradas().toString(); extra2 = m.getTipoPartida().name();
        } else {
            Utilitario u = (Utilitario) v;
            tipo = "UTILITARIO"; extra1 = u.getCapacidadeCarga().toString(); extra2 = u.getVolumeArmazenamento().toString();
        }
        return String.join(";", v.getIdVeiculo().toString(), tipo, v.getPlaca(), v.getMarca(), v.getModelo(), v.getAno(),
                Double.toString(v.getQuilometragem()), v.getValorDiaria().toString(), v.getSituacaoVeiculo().name(), extra1, extra2, extra3);
    }

    private void gravar(List<Veiculo> veiculos) {
        Path temp = null;
        try {
            Files.createDirectories(arquivo.toAbsolutePath().getParent());
            temp = Files.createTempFile(arquivo.toAbsolutePath().getParent(), ".veiculos-", ".tmp");
            Files.write(temp, veiculos.stream().map(this::linha).collect(Collectors.toList()), StandardCharsets.UTF_8);
            Files.move(temp, arquivo, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException erro) {
            throw new UncheckedIOException("Erro ao gravar veículos", erro);
        } finally {
            if (temp != null) {
                try {
                    Files.deleteIfExists(temp);
                } catch (IOException erro) {
                    throw new UncheckedIOException(erro);
                }
            }
        }
    }

    private String normalizarPlaca(String placa) { return placa.replace("-", "").toUpperCase(java.util.Locale.ROOT); }
}
