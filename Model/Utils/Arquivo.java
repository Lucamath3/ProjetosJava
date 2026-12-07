package br.uema.locadora.Model.Utils;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.InputStreamReader;
import java.io.OutputStreamWriter;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import br.uema.locadora.Model.Pessoa.Pessoa;

/**
 * Classe base para lidar com Streams nos arquivos.
 * Evita que em todas as demais classes haja necessidade de criar o Buffer, Writer ou Reader
 * Arquivo
 * @author Lucas Gomes e Lídia Maria
 * @since 06/12/2026
 * @version 1.0
 */
public class Arquivo {

    /**
     * Adiciona uma linha ao arquivo. Caso o arquivo não exista, tenta criá-lo.
     * Primeiro tentar criar o arquivo, caso não exista. Depois, tenta escrever no arquivo.
     * @param caminho caminho do arquivo
     * @param linha informação a ser inserida na linha
     */
    public static void adicionarLinha(String caminho, Pessoa linha) {
        Path diretorio = Path.of(caminho).toAbsolutePath().getParent();

        // 1. Tenta criar o arquivo
        try {
            Files.createDirectories(diretorio);
        } catch (IOException erro) {
            throw new UncheckedIOException("Erro ao criar diretório: " + diretorio, erro);
        }

        // 2. Tenta escrever no arquivo
        try (BufferedWriter escreverEmArquivo = new BufferedWriter(
                new OutputStreamWriter(
                        new FileOutputStream(caminho, true),
                        StandardCharsets.UTF_8))) {

            escreverEmArquivo.write(linha.toCSV());
            escreverEmArquivo.newLine();

        } catch (IOException erro) {
            throw new UncheckedIOException(
                    "Erro ao adicionar nova linha no arquivo: " + caminho, erro);
        }
    }

    /**
     * Lê as linhas do arquivo e retorna
     * @param caminho diretório do caminho do arquivo
     * @return conjunto de linhas do arquivo lido
     */
    public static List<String> lerLinhas(String caminho) {
        List<String> linhasDoArquivo = new ArrayList<>();
        File arquivo = new File(caminho);

        // Verifica se o arquivo foi aberto corretamente
        if (!arquivo.exists()) {
            return linhasDoArquivo;
        }
        
        // Tenta ler as linhas do arquivo por meio de um Buffer
        try (BufferedReader lerArquivo = new BufferedReader(
                new InputStreamReader(new FileInputStream(arquivo), StandardCharsets.UTF_8))) {
            String linha;
            // Faz a leitura de todas as linhas até encontrar null (final do arquivo)
            while ((linha = lerArquivo.readLine()) != null) {
                if (!linha.isBlank()) {
                    linhasDoArquivo.add(linha);
                }
            }
        } catch (IOException erro) {
            throw new UncheckedIOException("Erro ao ler linhas no arquivo: " + caminho, erro);
        }
        return linhasDoArquivo;
    }

    /**
     * Método que edita as linhas do arquivo aberto. Util para edição de informações.
     * @param caminho diretório do arquivo
     * @param linhas conjunto de linhas do arquivo
     */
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
