package  br.uema.locadora.Model.Pessoa;

import  br.uema.locadora.Enums.CargoFuncionario;
import br.uema.locadora.Enums.SituacaoCadastro;

import java.util.Objects;
import java.util.UUID;

/** Representa um funcionário da locadora. */
public class Funcionario extends Pessoa {

    private String matricula;
    private String cpf;
    private CargoFuncionario cargoFuncionario;
    private Double salarioFuncionario;
    private SituacaoCadastro situacaoCadastro = SituacaoCadastro.ATIVO;

    public SituacaoCadastro getSituacaoCadastro() { 
        return situacaoCadastro; 
    }
    public void setSituacaoCadastro(SituacaoCadastro situacao) {
        this.situacaoCadastro = Objects.requireNonNull(situacao);
     }

    // Construtor vazio
    public Funcionario() {
        super(); //Sobrescreve o construtor da classe Pessoa
    }

    public Funcionario(String matricula, CargoFuncionario cargoFuncionario, 
                      Double salarioFuncionario){
        this.matricula = matricula;
        this.cargoFuncionario = cargoFuncionario;
        this.salarioFuncionario = salarioFuncionario;
    }

    public Funcionario(UUID id, String matricula, CargoFuncionario cargo, Double salario) {
        super(id);
        this.matricula = matricula;
        this.cargoFuncionario = cargo;
        this.salarioFuncionario = salario;
    }

    // Getters
    public String getCPF() {
        return cpf;
    }

    public void setCPF(String cpf) {
        this.cpf = cpf;
    }

    public String getMatricula(){
        return this.matricula;
    }

    public CargoFuncionario getCargoFuncionario(){
        return this.cargoFuncionario;
    }

    public Double getSalarioFuncionario(){
        return this.salarioFuncionario;
    }

    //Setters

    public void setNovaMatricula(String novaMatricula){
        this.matricula = novaMatricula;
    }

    public void setNovoCargo(CargoFuncionario novoCargo){
        this.cargoFuncionario = novoCargo;
    }

    public void setNovoSalario(Double novoSalario){
        this.salarioFuncionario = novoSalario;
    }

    @Override
    public String toCSV() {
        return super.toCSV() + ";" + 
        matricula + ";" + 
        cargoFuncionario + ";" + 
        salarioFuncionario + ";" + 
        (cpf == null ? "" : cpf) + 
        ";" + situacaoCadastro;
    }
}
