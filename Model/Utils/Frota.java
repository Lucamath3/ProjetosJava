package br.uema.locadora.Model.Utils;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.Optional;

import br.uema.locadora.Interfaces.Repositorio;
import br.uema.locadora.Model.Veiculo.Veiculo;
import br.uema.locadora.Enums.Situacao;
import br.uema.locadora.Enums.SituacaoLocacao;


/**
 * Classe que reune métodos de validação dos veículos e CRUD.
 * Frota
 */
public class Frota implements Repositorio<Veiculo, String> {
    
    // Variáveis da classe
    private final List<Veiculo> veiculos = new ArrayList<>();
    private final List<Locacao> locacoes = new ArrayList<>();

    /**
     * Registra uma locação
     * @param locacao
     */
    void registrarLocacao(Locacao locacao) { 
        locacoes.add(locacao); 
    }

    @Override
    public boolean salvar(Veiculo veiculo) {
        Objects.requireNonNull(veiculo, "O veículo é obrigatório.");
        if (buscarVeiculo(veiculo.getPlaca()) != null) 
            return false;
        adicionarVeiculo(veiculo);
        return true;
    }

    @Override
    public Optional<Veiculo> buscarPorId(String placa) {
        return Optional.ofNullable(buscarVeiculo(placa));
    }

    @Override
    public List<Veiculo> listarTodos() {
        return getVeiculos();
    }

    @Override
    public boolean atualizar(Veiculo veiculo) {
        Objects.requireNonNull(veiculo, "O veículo é obrigatório.");
        for (int i = 0; i < veiculos.size(); i++) {
            if (mesmaPlaca(veiculos.get(i).getPlaca(), veiculo.getPlaca())) {
                veiculos.set(i, veiculo);
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean remover(String placa) {
        Veiculo veiculo = buscarVeiculo(placa);
        return veiculo != null && removerVeiculo(veiculo);
    }

    public void adicionarVeiculo(Veiculo veiculo) {
        Objects.requireNonNull(veiculo, "O veículo é obrigatório.");
        if (buscarVeiculo(veiculo.getPlaca()) != null) {
            throw new IllegalArgumentException("O veículo ou a placa já pertence à frota.");
        }
        veiculos.add(veiculo);
    }

    public boolean removerVeiculo(Veiculo veiculo) {
        if (veiculo != null && veiculos.contains(veiculo)
                && locacoes.stream().anyMatch(l -> mesmaPlaca(l.getVeiculo().getPlaca(), veiculo.getPlaca()))) {
            if (locacoes.stream().anyMatch(l -> mesmaPlaca(l.getVeiculo().getPlaca(), veiculo.getPlaca())
                    && l.getSituacao() == SituacaoLocacao.ATIVA)) return false;
            veiculo.setAlterarSituacao(Situacao.INATIVO);
            return true;
        }
        return veiculos.remove(veiculo);
    }

    public Veiculo buscarVeiculo(String placa) {
        Objects.requireNonNull(placa, "A placa é obrigatória.");
        for (Veiculo veiculo : veiculos) {
            if (mesmaPlaca(veiculo.getPlaca(), placa))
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

    private boolean mesmaPlaca(String primeira, String segunda) {
        return Objects.requireNonNull(primeira,
             "A placa é obrigatória.").replace("-", "").trim()
                .equalsIgnoreCase(Objects.requireNonNull(segunda, 
                    "A placa é obrigatória.").replace("-", "").trim());
    }
}
