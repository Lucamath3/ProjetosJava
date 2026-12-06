package Locadora.br.uema.locadora.Model.Pessoa;

import java.time.LocalDate;

public class ClientePessoaFisica extends Cliente{

    private String cpf;
    private String cnh;
    private LocalDate dataNascimento;

    
    public ClientePessoaFisica(){
        super();
    }

    public ClientePessoaFisica(String cpf, String cnh, LocalDate dataNascimento){
        this.cpf = cpf;
        this.cnh = cnh;
        this.dataNascimento = dataNascimento;
    }
    
    
    // Gettes

    String getCNH(){
        return this.cnh;
    }

    LocalDate getDataNascimento(){
        return this.dataNascimento;
    }
    
    // Método para obter o CPF. Equivale a getCPF
    @Override
    public String getDocumentoIdentificacao() {
        return this.cpf;
    }

    //Setters

    void setCPF(String cpf){
        this.cpf = cpf;
    }

    void setCNH(String cnh){
        this.cnh = cnh;
    }

    void setDataNascimento(LocalDate dataNascimento){
        this.dataNascimento = dataNascimento;
    }
    
}
