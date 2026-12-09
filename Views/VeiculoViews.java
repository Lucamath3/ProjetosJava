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
            System.out.println("\n=================================");
            System.out.println("GERENCIAMENTO DE VEÍCULOS");
            System.out.println("1. Cadastrar automóvel");
            System.out.println("2. Cadastrar motocicleta");
            System.out.println("3. Cadastrar utilitário");
            System.out.println("4. Consultar veículo");
            System.out.println("5. Listar veículos");
            System.out.println("6. Atualizar veículo");
            System.out.println("7. Remover ou inativar veículo");
            System.out.println("8. Consultar disponibilidade");
            System.out.println("9. Voltar");
            System.out.println("=================================");
            System.out.print("Selecione uma opção: ");
            if (!entrada.hasNextLine()) {
                return;
            }
            String opcao = entrada.nextLine().trim();
            try {
                switch (opcao) {
                    case "1":
                    case "2":
                    case "3":
                        Veiculo novo;
                        if (opcao.equals("1")) {
                            novo = new Automovel();
                        }
                        else if (opcao.equals("2")) {
                            novo = new Motocicleta();
                        }
                        else {
                            novo = new Utilitario();
                        }
                        novo.setAlterarSituacao(Situacao.DISPONIVEL);
                        preencher(novo);
                        System.out.println(service.cadastrar(novo) ? "Veículo cadastrado." : "Dados inválidos ou placa já cadastrada.");
                        break;
                    case "4":
                        service.consultar(ler("Placa: ")).ifPresentOrElse(this::mostrar, () -> System.out.println("Veículo não encontrado."));
                        break;
                    case "5":
                        List<Veiculo> veiculos = service.listar();
                        if (veiculos.isEmpty()) {
                            System.out.println("Nenhum veículo cadastrado.");
                        }
                        else veiculos.forEach(this::mostrar);
                        break;
                    case "6":
                        Veiculo veiculo = service.consultar(ler("Placa: ")).orElse(null);
                        if (veiculo == null) { System.out.println("Veículo não encontrado."); break; }
                        System.out.println("Informe todos os dados atualizados.");
                        preencher(veiculo);
                        System.out.println(service.atualizar(veiculo) ? "Veículo atualizado." : "Dados inválidos ou placa já cadastrada.");
                        break;
                    case "7":
                        String placa = ler("Placa: ");
                        System.out.println(service.alterarSituacao(placa, Situacao.INATIVO) ? "Veículo inativado."
                                : "Veículo não encontrado ou inativação não permitida.");
                        break;
                    case "8":
                        service.consultar(ler("Placa: ")).ifPresentOrElse(
                                v -> System.out.println(v.estaDisponivel() ? "Veículo disponível para locação."
                                        : "Veículo indisponível para locação. Situação: " + v.getSituacaoVeiculo()),
                                () -> System.out.println("Veículo não encontrado."));
                        break;
                    case "9": return;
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
