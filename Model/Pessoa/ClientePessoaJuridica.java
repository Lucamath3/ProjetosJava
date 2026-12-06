package Locadora.br.uema.locadora.Model.Pessoa;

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


    //Setters
    void setCNPJ(String cnpj){
        this.cnpj = cnpj;
    }

    void setRazaoSocial(String razaoSocial){
        this.razaoSocial = razaoSocial;
    }

    void setResponsavelLegal(String responsavelLegal){
        this.responsavelLegal = responsavelLegal;
    }

}
