package br.uema.locadora.Model.Utils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.UUID;

import br.uema.locadora.Interfaces.Repositorio;
import br.uema.locadora.Model.Veiculo.Veiculo;
import br.uema.locadora.Enums.Situacao;
import br.uema.locadora.Enums.SituacaoLocacao;

public class Frota implements Serializable, Repositorio<Veiculo, UUID> {
    private final List<Veiculo> veiculos = new ArrayList<>();
    private final List<Locacao> locacoes = new ArrayList<>();

    void registrarLocacao(Locacao locacao) { locacoes.add(locacao); }

    @Override
    public boolean salvar(Veiculo veiculo) {
        Objects.requireNonNull(veiculo, "O veículo é obrigatório.");
        if (buscarVeiculo(veiculo.getIdVeiculo()) != null || placaEmUso(veiculo)) return false;
        adicionarVeiculo(veiculo);
        return true;
    }

    @Override
    public Optional<Veiculo> buscarPorId(UUID id) {
        return Optional.ofNullable(buscarVeiculo(id));
    }

    @Override
    public List<Veiculo> listarTodos() {
        return getVeiculos();
    }

    @Override
    public boolean atualizar(Veiculo veiculo) {
        Objects.requireNonNull(veiculo, "O veículo é obrigatório.");
        if (placaEmUso(veiculo)) return false;
        for (int i = 0; i < veiculos.size(); i++) {
            if (veiculos.get(i).getIdVeiculo().equals(veiculo.getIdVeiculo())) {
                veiculos.set(i, veiculo);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean remover(UUID id) {
        Veiculo veiculo = buscarVeiculo(id);
        return veiculo != null && removerVeiculo(veiculo);
    }

    public void adicionarVeiculo(Veiculo veiculo) {
        Objects.requireNonNull(veiculo, "O veículo é obrigatório.");
        if (buscarVeiculo(veiculo.getIdVeiculo()) != null || placaEmUso(veiculo)) {
            throw new IllegalArgumentException("O veículo ou a placa já pertence à frota.");
        }
        veiculos.add(veiculo);
    }

    public boolean removerVeiculo(Veiculo veiculo) {
        if (veiculo != null && veiculos.contains(veiculo)
                && locacoes.stream().anyMatch(l -> l.getVeiculo().getIdVeiculo().equals(veiculo.getIdVeiculo()))) {
            if (locacoes.stream().anyMatch(l -> l.getVeiculo().getIdVeiculo().equals(veiculo.getIdVeiculo())
                    && l.getSituacao() == SituacaoLocacao.ATIVA)) return false;
            veiculo.setAlterarSituacao(Situacao.INATIVO);
            return true;
        }
        return veiculos.remove(veiculo);
    }

    public Veiculo buscarVeiculo(UUID idVeiculo) {
        for (Veiculo veiculo : veiculos) {
            if (veiculo.getIdVeiculo().equals(idVeiculo))
                return veiculo;
        }
        return null;
    }

    public List<Veiculo> getVeiculos() {
        return Collections.unmodifiableList(veiculos);
    }

    public List<Veiculo> getVeiculosDisponiveis() {
        List<Veiculo> disponiveis = new ArrayList<>();
        for (Veiculo veiculo : veiculos) {
            if (veiculo.getDisponibilidade())
                disponiveis.add(veiculo);
        }
        return Collections.unmodifiableList(disponiveis);
    }

    private boolean placaEmUso(Veiculo veiculo) {
        String placa = Objects.requireNonNull(veiculo.getPlaca(), "A placa é obrigatória.")
                .replace("-", "").trim();
        return veiculos.stream().anyMatch(outro -> !outro.getIdVeiculo().equals(veiculo.getIdVeiculo())
                && outro.getPlaca().replace("-", "").trim().equalsIgnoreCase(placa));
    }
}
