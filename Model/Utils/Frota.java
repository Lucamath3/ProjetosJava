package br.uema.locadora.Model.Utils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import br.uema.locadora.Interfaces.Repositorio;
import br.uema.locadora.Model.Veiculo.Veiculo;

public class Frota implements Serializable, Repositorio<Veiculo, UUID> {
    private final List<Veiculo> veiculos = new ArrayList<>();

    @Override
    public void salvar(Veiculo veiculo) {
        adicionarVeiculo(veiculo);
    }

    @Override
    public Veiculo buscarPorId(UUID id) {
        return buscarVeiculo(id);
    }

    @Override
    public List<Veiculo> listarTodos() {
        return getVeiculos();
    }

    @Override
    public void atualizar(Veiculo veiculo) {
        Objects.requireNonNull(veiculo, "O veículo é obrigatório.");
        for (int i = 0; i < veiculos.size(); i++) {
            if (veiculos.get(i).getIdVeiculo().equals(veiculo.getIdVeiculo())) {
                veiculos.set(i, veiculo);
                return;
            }
        }
        throw new IllegalArgumentException("O veículo não pertence à frota.");
    }

    @Override
    public boolean remover(UUID id) {
        Veiculo veiculo = buscarVeiculo(id);
        return veiculo != null && removerVeiculo(veiculo);
    }

    public void adicionarVeiculo(Veiculo veiculo) {
        Objects.requireNonNull(veiculo, "O veículo é obrigatório.");
        if (buscarVeiculo(veiculo.getIdVeiculo()) != null) {
            throw new IllegalArgumentException("O veículo já pertence à frota.");
        }
        veiculos.add(veiculo);
    }

    public boolean removerVeiculo(Veiculo veiculo) {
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
}
