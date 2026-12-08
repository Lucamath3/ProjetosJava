package br.uema.locadora.Model.Pessoa;

import java.time.LocalDate;
import java.util.UUID;

/** Representa um cliente cadastrado como pessoa física. */
public class ClientePessoaFisica extends Cliente {

    private String cpf;
    private String cnh;
    private LocalDate dataNascimento;

    public ClientePessoaFisica() {
        super();
    }

    public ClientePessoaFisica(String cpf, String cnh, LocalDate dataNascimento) {
        this.cpf = cpf;
        this.cnh = cnh;
        this.dataNascimento = dataNascimento;
    }

    public ClientePessoaFisica(UUID idPessoa, String cpf, String cnh, LocalDate dataNascimento) {
        super(idPessoa);
        this.cpf = cpf;
        this.cnh = cnh;
        this.dataNascimento = dataNascimento;
    }

    // Métodos

    @Override
    public String toCSV() {
        return super.toCSV() + ";" +
                this.cpf + ";" +
                this.cnh + ";" +
                this.dataNascimento;
    }

    // Gettes

    public String getCNH() {
        return this.cnh;
    }

    public LocalDate getDataNascimento() {
        return this.dataNascimento;
    }

    // Método para obter o CPF. Equivale a getCPF
    @Override
    public String getDocumentoIdentificacao() {
        return this.cpf;
    }

    // Setters

    public void setCPF(String cpf) {
        this.cpf = cpf;
    }

    public void setCNH(String cnh) {
        this.cnh = cnh;
    }

    public void setDataNascimento(LocalDate dataNascimento) {
        this.dataNascimento = dataNascimento;
    }

}
