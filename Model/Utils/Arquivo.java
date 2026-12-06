package br.uema.locadora.Model.Utils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

public class Arquivo {


    public static void adicionarLinha(String caminho, String linha){
        try (BufferedWriter escreverEmArquivo = new BufferedWriter(
            new OutputStreamWriter(new FileOutputStream(caminho, true), 
            StandardCharsets.UTF_8))){
                escreverEmArquivo.write(linha);
                escreverEmArquivo.newLine();
        } catch (IOException erro){
            throw new RuntimeException("Erro ao adicionar nova linha no arquivo: " + caminho, erro);
        }
    }

    public static List<String> lerLinhas(String caminho){
        List<String> linhasDoArquivo = new ArrayList<>();
        File arquivo = new File(caminho);

        // Verifica se o arquivo foi aberto corretamente
        if(!arquivo.exists()){
            return linhasDoArquivo;
        }

        try (BufferedReader lerArquivo = new BufferedReader(
            new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))){
                String linha ;
                while((linha = lerArquivo.readLine()) != null){
                    if (!linha.isBlank()){
                        linhasDoArquivo.add(linha);
                    }
                }
            } catch (IOException erro) {
                throw new RuntimeException("Erro ao ler linhas no arquivo: " + caminho, erro);
            }
            return linhasDoArquivo;
    }

    public static void sobrescreverLinhas(String caminho, List<String> linhas) {
        try (BufferedWriter sobrescreverLinhasArquivo = new BufferedWriter(
                new OutputStreamWriter(new FileOutputStream(caminho, false), StandardCharsets.UTF_8))) {
            for (String linha : linhas) {
                sobrescreverLinhasArquivo.write(linha);
                sobrescreverLinhasArquivo.newLine();
            }
        } catch (IOException e) {
            throw new RuntimeException("Erro ao sobrescrever o arquivo: " + caminho, e);
        }
    }

}
