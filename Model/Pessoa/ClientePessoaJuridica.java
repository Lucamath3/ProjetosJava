package  br.uema.locadora.Model.Pessoa;

import java.util.UUID;

/** Representa um cliente cadastrado como pessoa jurídica. */
public class ClientePessoaJuridica extends Cliente {

    private String cnpj;
    private String razaoSocial;
    private String responsavelLegal;

    //Construtores

    public ClientePessoaJuridica(){
        super();
    }

    public ClientePessoaJuridica(String cnpj, String razaoSocial, 
        String responsavelLegal){
        
        this.cnpj = cnpj;
        this.razaoSocial = razaoSocial;
        this.responsavelLegal = responsavelLegal;
    }

    public ClientePessoaJuridica(UUID idPessoa, String cnpj, String razaoSocial, String responsavelLegal) {
        super(idPessoa);
        this.cnpj = cnpj;
        this.razaoSocial = razaoSocial;
        this.responsavelLegal = responsavelLegal;
    }

    @Override
    public String toCSV() {
        return super.toCSV() + ";" + this.cnpj + ";" + this.razaoSocial + ";" + this.responsavelLegal;
    }

    // Getters

    @Override
    public String getDocumentoIdentificacao() {
        return this.cnpj;
    }

    public String getRazaoSocial(){
        return this.razaoSocial;
    }

    public String responsavelLegal(){
        return this.responsavelLegal;
    }

    public String getResponsavelLegal() {
        return this.responsavelLegal;
    }


    //Setters
    public void setCNPJ(String cnpj){
        this.cnpj = cnpj;
    }

    public void setRazaoSocial(String razaoSocial){
        this.razaoSocial = razaoSocial;
    }

    public void setResponsavelLegal(String responsavelLegal){
        this.responsavelLegal = responsavelLegal;
    }

}
