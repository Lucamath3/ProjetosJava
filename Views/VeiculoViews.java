package br.uema.locadora.Views;

import java.io.UncheckedIOException;
import java.util.List;
import java.util.Locale;
import java.util.Scanner;
import br.uema.locadora.Enums.Situacao;
import br.uema.locadora.Enums.TipoCambio;
import br.uema.locadora.Enums.TipoPartida;
import br.uema.locadora.Model.Veiculo.Automovel;
import br.uema.locadora.Model.Veiculo.Motocicleta;
import br.uema.locadora.Model.Veiculo.Utilitario;
import br.uema.locadora.Model.Veiculo.Veiculo;
import br.uema.locadora.Services.VeiculoService;

/** Conduz o cadastro e a consulta de veículos no console. */
public class VeiculoViews {
    private final VeiculoService service;
    private final Scanner entrada;

    public VeiculoViews(VeiculoService service, Scanner entrada) { this.service = service; this.entrada = entrada; }

    public void executar() {
        while (true) {
            System.out.println("\nVeículos: 1 - Cadastrar | 2 - Consultar | 3 - Listar | 4 - Atualizar | 5 - Alterar situação | 0 - Voltar");
            if (!entrada.hasNextLine()) {
                return;
            }
            String opcao = entrada.nextLine().trim();
            try {
                switch (opcao) {
                    case "1":
                        String tipo = ler("Categoria (1 - Automóvel, 2 - Motocicleta, 3 - Utilitário): ");
                        Veiculo novo;
                        if (tipo.equals("1")) {
                            novo = new Automovel();
                        }
                        else if (tipo.equals("2")) {
                            novo = new Motocicleta();
                        }
                        else if (tipo.equals("3")) {
                            novo = new Utilitario();
                        }
                        else { System.out.println("Categoria inválida."); break; }
                        novo.setAlterarSituacao(Situacao.DISPONIVEL);
                        preencher(novo);
                        System.out.println(service.cadastrar(novo) ? "Veículo cadastrado." : "Dados inválidos ou placa já cadastrada.");
                        break;
                    case "2":
                        service.consultar(ler("Placa: ")).ifPresentOrElse(this::mostrar, () -> System.out.println("Veículo não encontrado."));
                        break;
                    case "3":
                        List<Veiculo> veiculos = service.listar();
                        if (veiculos.isEmpty()) {
                            System.out.println("Nenhum veículo cadastrado.");
                        }
                        else veiculos.forEach(this::mostrar);
                        break;
                    case "4":
                        Veiculo veiculo = service.consultar(ler("Placa: ")).orElse(null);
                        if (veiculo == null) { System.out.println("Veículo não encontrado."); break; }
                        System.out.println("Informe todos os dados atualizados.");
                        preencher(veiculo);
                        System.out.println(service.atualizar(veiculo) ? "Veículo atualizado." : "Dados inválidos ou placa já cadastrada.");
                        break;
                    case "5":
                        String placa = ler("Placa: ");
                        Situacao situacao = Situacao.valueOf(ler("Situação (DISPONIVEL/MANUTENCAO/INATIVO): ").toUpperCase(Locale.ROOT));
                        System.out.println(service.alterarSituacao(placa, situacao) ? "Situação atualizada."
                                : "Veículo não encontrado ou alteração de situação não permitida.");
                        break;
                    case "0": return;
                    default: System.out.println("Opção inválida.");
                }
            } catch (IllegalArgumentException erro) {
                System.out.println("Entrada inválida: " + erro.getMessage());
            } catch (UncheckedIOException | IllegalStateException erro) {
                System.out.println("Não foi possível concluir a operação: " + erro.getMessage());
                if (!entrada.hasNextLine()) {
                    return;
                }
            }
        }
    }

    private void preencher(Veiculo v) {
        v.setPlaca(ler("Placa: ").toUpperCase(Locale.ROOT));
        v.setMarca(ler("Marca: ")); v.setModelo(ler("Modelo: ")); v.setAno(ler("Ano: "));
        v.setAtualizarQuilometragem(Double.parseDouble(ler("Quilometragem: ")));
        v.setValorDiaria(Double.valueOf(ler("Valor da diária: ")));
        if (v instanceof Automovel) {
            Automovel a = (Automovel) v;
            a.setQuantidadePortaas(Integer.valueOf(ler("Portas: ")));
            a.setQuantidadePassageiros(Integer.valueOf(ler("Passageiros: ")));
            a.setTipoCambio(TipoCambio.valueOf(ler("Câmbio (MANUAL/AUTOMATICO): ").toUpperCase(Locale.ROOT)));
        } else if (v instanceof Motocicleta) {
            Motocicleta m = (Motocicleta) v;
            m.setCilindrada(Integer.valueOf(ler("Cilindradas: ")));
            m.setTipoPartida(TipoPartida.valueOf(ler("Partida (ELETRICA/PEDAL): ").toUpperCase(Locale.ROOT)));
        } else {
            Utilitario u = (Utilitario) v;
            u.setCapacidadeCarga(Double.valueOf(ler("Capacidade de carga (toneladas): ")));
            u.setCapacidadeVolumeArmazenamento(Double.valueOf(ler("Volume de armazenamento (m³): ")));
        }
    }

    private void mostrar(Veiculo v) {
        System.out.println("\nCategoria: " + v.getClass().getSimpleName() + "\nPlaca: " + v.getPlaca()
                + "\nMarca: " + v.getMarca() + "\nModelo: " + v.getModelo() + "\nAno: " + v.getAno()
                + "\nQuilometragem: " + v.getQuilometragem() + "\nDiária: " + v.getValorDiaria() + "\nSituação: " + v.getSituacaoVeiculo());
        if (v instanceof Automovel) {
            Automovel a = (Automovel) v;
            System.out.println("Portas: " + a.getQuantidadePortas() + "\nPassageiros: " + a.getQuantiadePassageiros() + "\nCâmbio: " + a.getTipoCambio());
        } else if (v instanceof Motocicleta) {
            Motocicleta m = (Motocicleta) v;
            System.out.println("Cilindradas: " + m.getCilindradas() + "\nPartida: " + m.getTipoPartida());
        } else {
            Utilitario u = (Utilitario) v;
            System.out.println("Capacidade de carga (t): " + u.getCapacidadeCarga() + "\nVolume (m³): " + u.getVolumeArmazenamento());
        }
    }

    private String ler(String mensagem) {
        System.out.print(mensagem);
        if (!entrada.hasNextLine()) {
            throw new IllegalStateException("Fim da entrada");
        }
        return entrada.nextLine().trim();
    }
}
