package  br.uema.locadora.Model.Utils;

import java.io.Serializable;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;
import java.util.UUID;

import br.uema.locadora.Enums.TipoVistoria;
import br.uema.locadora.Model.Pessoa.Funcionario;

/** Representa uma vistoria de veículo em uma locação. */
public class Vistoria implements Serializable {
    private final UUID idVistoria;
    private Locacao locacao;
    private Funcionario funcionario;
    private LocalDate dataVistoria;
    private TipoVistoria tipo;
    private String observacao;
    private final List<ItemVistoria> itens;

    public Vistoria() {
        this.idVistoria = UUID.randomUUID();
        this.itens = new ArrayList<>();
    }

    public Vistoria(Locacao locacao, Funcionario funcionario, LocalDate dataVistoria, TipoVistoria tipo) {
        this();
        this.locacao = Objects.requireNonNull(locacao, "A locação é obrigatória.");
        this.funcionario = Objects.requireNonNull(funcionario, "O funcionário é obrigatório.");
        this.dataVistoria = Objects.requireNonNull(dataVistoria, "A data da vistoria é obrigatória.");
        this.tipo = Objects.requireNonNull(tipo, "O tipo da vistoria é obrigatório.");
    }

    public void adicionarItem(ItemVistoria item) {
        Objects.requireNonNull(item, "O item é obrigatório.");
        if (itens.contains(item)) {
            throw new IllegalArgumentException("O item já pertence à vistoria.");
        }
        itens.add(item);
    }

    public boolean removerItem(ItemVistoria item) {
        return itens.remove(item);
    }

    public UUID getIdVistoria() {
        return idVistoria;
    }

    public Locacao getLocacao() {
        return locacao;
    }

    public void setLocacao(Locacao locacao) {
        this.locacao = locacao;
    }

    public Funcionario getFuncionario() {
        return funcionario;
    }

    public void setFuncionario(Funcionario funcionario) {
        this.funcionario = funcionario;
    }

    public LocalDate getDataVistoria() {
        return dataVistoria;
    }

    public void setDataVistoria(LocalDate dataVistoria) {
        this.dataVistoria = dataVistoria;
    }

    public TipoVistoria getTipo() {
        return tipo;
    }

    public void setTipo(TipoVistoria tipo) {
        this.tipo = tipo;
    }

    public String getObservacao() {
        return observacao;
    }

    public void setObservacao(String observacao) {
        this.observacao = observacao;
    }

    public List<ItemVistoria> getItens() {
        return Collections.unmodifiableList(itens);
    }
}
