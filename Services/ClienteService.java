package br.uema.locadora.Services;

import java.util.Scanner;

import br.uema.locadora.Model.Pessoa.Cliente;
import br.uema.locadora.Model.Utils.Validador;

// O sistema deverá permitir cadastrar, consultar, listar, atualizar e remover clientes,
// considerando as particularidades de pessoas físicas e jurídicas

public class ClienteService {
    private Cliente cliente;
    private
    Scanner scan = new Scanner(System.in);
    

    public void cadastrarCliente(){
        String nome;
        System.out.print("Digite o nome do cliente: ");
        nome = scan.nextLine().strip();

       
     
    }

}
