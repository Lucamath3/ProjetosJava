package br.uema.locadora.Model.Pessoa;

import java.io.Serializable;
import java.util.Objects;
import java.util.UUID;

/** Representa os dados comuns de uma pessoa. */
public class Pessoa implements Serializable {

    private final UUID idPessoa;
    private String nomePessoa;
    private String telefone;
    private String email;
    private String endereco;

    // Construtor do Método

    public Pessoa(String nomePessoa, String telefone, String email, String endereco) {
        // Atribui um idUnico a pessoa
        this.idPessoa = UUID.randomUUID();
        this.nomePessoa = nomePessoa;
        this.telefone = telefone;
        this.email = email;
        this.endereco = endereco;
    }

    // Construtor vazio com apenas o ID para herança
    public Pessoa() {
        this.idPessoa = UUID.randomUUID();
    };

    protected Pessoa(UUID idPessoa) {
        this.idPessoa = Objects.requireNonNull(idPessoa);
    }

    // Métodos

    public String toCSV() {
        return String.join(";",
                this.idPessoa.toString(),
                this.nomePessoa,
                this.telefone,
                this.email,
                this.endereco);
    }

    // Getters
    public UUID getIdPessoa() {
        return this.idPessoa;
    }

    public String getNomePessoa() {
        return this.nomePessoa;
    }

    public String getTelefone() {
        return this.telefone;
    }

    public String getEmail() {
        return this.email;
    }

    public String getEndereco() {
        return this.endereco;
    }

    // Setters
    public void setNomePessoa(String novoNome) {
        this.nomePessoa = novoNome;
    }

    public void setTelefone(String novoTelefone) {
        this.telefone = novoTelefone;
    }

    public void setEmail(String novoEmail) {
        this.email = novoEmail;
    }

    public void setEndereco(String novoEndereco) {
        this.endereco = novoEndereco;
    }

}
