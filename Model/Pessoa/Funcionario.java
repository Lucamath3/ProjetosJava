package Locadora.br.uema.locadora.Model.Pessoa;

import Locadora.br.uema.locadora.Enums.CargoFuncionario;

public class Funcionario extends Pessoa {

    private String matricula;
    private CargoFuncionario cargoFuncionario;
    private Double salarioFuncionario;

    // Construtor vazio
    public Funcionario() {
        super(); //Sobrescreve o construtor da classe Pessoa
    }

    public Funcionario(String matricula, 
                      CargoFuncionario cargoFuncionario, 
                      Double salarioFuncionario){
        this.matricula = matricula;
        this.cargoFuncionario = cargoFuncionario;
        this.salarioFuncionario = salarioFuncionario;
    }

    // Getters
    String getMatricula(){
        return this.matricula;
    }

    CargoFuncionario getCargoFuncionario(){
        return this.cargoFuncionario;
    }

    Double getSalarioFuncionario(){
        return this.salarioFuncionario;
    }

    //Setters

    void setNovaMatricula(String novaMatricula){
        this.matricula = novaMatricula;
    }

    void setNovoCargo(CargoFuncionario novoCargo){
        this.cargoFuncionario = novoCargo;
    }

    void setNovoSalario(Double novoSalario){
        this.salarioFuncionario = novoSalario;
    }
}
