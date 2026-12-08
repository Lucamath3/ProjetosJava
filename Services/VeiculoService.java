package br.uema.locadora.Services;

import java.util.List;
import java.util.Optional;

import br.uema.locadora.Enums.Situacao;
import br.uema.locadora.Model.Veiculo.Automovel;
import br.uema.locadora.Model.Veiculo.Motocicleta;
import br.uema.locadora.Model.Veiculo.Utilitario;
import br.uema.locadora.Model.Veiculo.Veiculo;
import br.uema.locadora.Repository.VeiculoRepository;

/** Coordena o cadastro, a consulta e a manutenção de veículos. */
public class VeiculoService {
    private final VeiculoRepository repository;

    public VeiculoService(VeiculoRepository repository) { this.repository = java.util.Objects.requireNonNull(repository); }

    public boolean cadastrar(Veiculo veiculo) {
        return valido(veiculo) && veiculo.getSituacaoVeiculo() == Situacao.DISPONIVEL && repository.salvar(veiculo);
    }

    public Optional<Veiculo> consultar(String placa) { return repository.buscarPorPlaca(placa); }
    public List<Veiculo> listar() { return repository.listarTodos(); }

    public List<Veiculo> listarEmManutencao() {
        return repository.listarTodos().stream()
                .filter(veiculo -> veiculo.getSituacaoVeiculo() == Situacao.MANUTENCAO)
                .collect(java.util.stream.Collectors.toList());
    }

    public void encaminharParaManutencao(String placa) {
        Veiculo veiculo = consultar(placa)
                .orElseThrow(() -> new IllegalArgumentException("Veículo não encontrado."));
        if (veiculo.getSituacaoVeiculo() == Situacao.LOCADO)
            throw new IllegalStateException("Encerre a locação antes de encaminhar o veículo à manutenção.");
        if (veiculo.getSituacaoVeiculo() == Situacao.MANUTENCAO)
            throw new IllegalStateException("O veículo já está em manutenção.");
        if (!alterarSituacao(placa, Situacao.MANUTENCAO))
            throw new IllegalStateException("Não foi possível encaminhar o veículo à manutenção.");
    }

    public void liberarDaManutencao(String placa) {
        Veiculo veiculo = consultar(placa)
                .orElseThrow(() -> new IllegalArgumentException("Veículo não encontrado."));
        if (veiculo.getSituacaoVeiculo() != Situacao.MANUTENCAO)
            throw new IllegalStateException("O veículo não está em manutenção.");
        if (!alterarSituacao(placa, Situacao.DISPONIVEL))
            throw new IllegalStateException("Não foi possível liberar o veículo.");
    }

    public boolean atualizar(Veiculo veiculo) {
        if (!valido(veiculo)) {
            return false;
        }
        Optional<Veiculo> existente = repository.buscarPorId(veiculo.getIdVeiculo());
        if (existente.isEmpty() || existente.get().getSituacaoVeiculo() == Situacao.LOCADO
                || existente.get().getSituacaoVeiculo() != veiculo.getSituacaoVeiculo()
                || existente.get().getClass() != veiculo.getClass()) {
            return false;
        }
        return repository.atualizar(veiculo);
    }

    public boolean alterarSituacao(String placa, Situacao situacao) {
        if (situacao == null || situacao == Situacao.LOCADO) {
            return false;
        }
        Optional<Veiculo> existente = consultar(placa);
        if (existente.isEmpty() || existente.get().getSituacaoVeiculo() == Situacao.LOCADO) {
            return false;
        }
        Veiculo veiculo = existente.get();
        return repository.alterarSituacao(veiculo, situacao);
    }

    private boolean valido(Veiculo v) {
        if (v == null || v.getPlaca() == null || !v.getPlaca().toUpperCase(java.util.Locale.ROOT).matches("[A-Z]{3}-?[0-9][A-Z0-9][0-9]{2}")
                || !texto(v.getMarca()) || !texto(v.getModelo()) || v.getAno() == null || !v.getAno().matches("[0-9]{4}")
                || !Double.isFinite(v.getQuilometragem()) || v.getQuilometragem() < 0 || v.getValorDiaria() == null
                || !Double.isFinite(v.getValorDiaria()) || v.getValorDiaria() <= 0 || v.getSituacaoVeiculo() == null) {
            return false;
        }
        if (v instanceof Automovel) {
            Automovel a = (Automovel) v;
            return a.getQuantidadePortas() != null && a.getQuantidadePortas() > 0 && a.getQuantiadePassageiros() != null
                    && a.getQuantiadePassageiros() > 0 && a.getTipoCambio() != null;
        }
        if (v instanceof Motocicleta) {
            Motocicleta m = (Motocicleta) v;
            return m.getCilindradas() != null && m.getCilindradas() > 0 && m.getTipoPartida() != null;
        }
        if (v instanceof Utilitario) {
            Utilitario u = (Utilitario) v;
            return u.getCapacidadeCarga() != null && Double.isFinite(u.getCapacidadeCarga()) && u.getCapacidadeCarga() > 0
                    && u.getVolumeArmazenamento() != null && Double.isFinite(u.getVolumeArmazenamento()) && u.getVolumeArmazenamento() > 0;
        }
        return false;
    }

    private boolean texto(String valor) {
        return valor != null && !valor.isBlank() && !valor.contains(";") && !valor.contains("\n") && !valor.contains("\r");
    }
}
