package br.uema.locadora.Model.Pessoa;

import java.time.LocalDate;
import java.util.UUID;

import br.uema.locadora.Enums.SituacaoCadastro;

/** Representa os dados comuns de um cliente. */
public abstract class Cliente extends Pessoa {

    private LocalDate dataCadastro;
    private SituacaoCadastro situacaoCadastro;

    // Construtor vazio
    public Cliente() {
        super(); // Sobrescreve o construtor da classe Pessoa
    }

    protected Cliente(UUID idPessoa) {
        super(idPessoa);
    }

    // Construtor completo utilizando o contrutor herdado de Pessoa
    public Cliente(String nomePessoa, String telefone, String email,
            String endereco, LocalDate dataCadastro, SituacaoCadastro situacaoCadastro) {
        super(nomePessoa, telefone, email, endereco);
        this.dataCadastro = dataCadastro;
        this.situacaoCadastro = situacaoCadastro;
    }
    // Métodos

    @Override
    public String toCSV() {
        return super.toCSV() + ";" +
                this.dataCadastro + ";" +
                this.situacaoCadastro.name();
    }

    // Getters
    public LocalDate getDataCadastro() {
        return dataCadastro;
    }

    public SituacaoCadastro getSituacaoCadastro() {
        return situacaoCadastro;
    }

    // Método abstrato que retornará o CPF ou CNPJ
    public abstract String getDocumentoIdentificacao();

    // Setters

    public void setDataCadastro(LocalDate dataCadastro) {
        this.dataCadastro = dataCadastro;
    }

    public void setSituacaoCadastro(SituacaoCadastro situacaoCadastro) {
        this.situacaoCadastro = situacaoCadastro;
    }
}
