# Locadora UEM.IA

Sistema de locadora de veículos com interface de linha de comando. Permite gerenciar clientes, funcionários e veículos, registrar locações e devoluções e consultar pagamentos, vistorias e relatórios.

## Execução

É necessário ter o JDK 11 ou superior. Na raiz do projeto, compile e execute:

```sh
javac -d out $(find br -name '*.java')
java -cp out br.uema.locadora.Views.MenuPrincipal
```

Use as opções numéricas dos menus. Em cada submenu, `0` retorna ao menu principal; no menu principal, `10` encerra o sistema. Informe datas no formato `AAAA-MM-DD` e valores numéricos com ponto decimal, quando necessário.

## Funcionalidades

- **Clientes:** cadastro, consulta por CPF ou CNPJ, listagem, atualização e remoção. O documento pode ser informado com ou sem pontuação.
- **Funcionários:** cadastro, consulta por CPF, listagem, atualização e remoção. A matrícula e o CPF não podem estar duplicados.
- **Veículos:** cadastro, consulta por placa, listagem, atualização e alteração de situação. Há automóveis, motocicletas e utilitários; placas duplicadas não são permitidas. As situações são `DISPONIVEL`, `LOCADO`, `MANUTENCAO` e `INATIVO`.
- **Locações:** registro por CPF ou CNPJ do cliente, CPF do funcionário e placa do veículo. São solicitadas as datas, a quilometragem e a vistoria de retirada. O sistema gera um identificador e apresenta o valor previsto. Somente veículos disponíveis podem ser locados.
- **Devoluções e vistorias:** registro da data efetiva, quilometragem final, vistoria, despesas adicionais e situação do veículo após a devolução. As vistorias avaliam pneus, pintura, faróis, interior, freios e percentual de combustível, além de observações e danos. O histórico pode ser consultado pela placa.
- **Pagamentos:** registro de um pagamento integral por locação finalizada, consulta, listagem e quitação. As formas são PIX, dinheiro, cartão de crédito e cartão de débito. Um pagamento pode permanecer pendente até sua quitação.
- **Manutenção:** encaminhamento, listagem e liberação de veículos. Um veículo locado não pode ser encaminhado diretamente para manutenção; a locação deve ser encerrada primeiro.
- **Relatórios:** clientes; todos os veículos; veículos disponíveis, locados e em manutenção; locações por cliente ou veículo; locações em atraso; e pagamentos pendentes.

Clientes e funcionários que possuem locações são inativados ao solicitar sua remoção, preservando os cadastros e o histórico. Veículos com histórico também são inativados; se estiverem locados, é necessário encerrar a locação antes. Os identificadores internos de pessoas e veículos são UUIDs; nas telas, a identificação é feita por documento ou placa. Locações e pagamentos também possuem identificadores próprios.

## Cálculo da locação

O período contratado é a diferença entre as datas de retirada e devolução prevista, com cobrança mínima de uma diária. Cada categoria calcula o valor previsto de forma própria:

| Categoria | Cálculo |
| --- | --- |
| Automóvel | Diária × dias |
| Motocicleta | Diária × dias, com desconto de 10% |
| Utilitário | Diária × dias, com acréscimo de 15% |

Na devolução, o valor final corresponde ao valor contratado, mais as diárias em atraso com multa de 20% sobre elas, mais as despesas adicionais informadas. Novas locações armazenam a diária contratada, de modo que alterações posteriores na diária do veículo não mudem os valores já contratados.

O relatório de atrasos considera as locações ainda ativas cuja data prevista já passou. O relatório de pagamentos pendentes mostra pagamentos registrados com situação pendente.

## Armazenamento

Os dados são salvos na pasta `db`, relativa ao diretório em que a aplicação é executada:

| Arquivo | Conteúdo |
| --- | --- |
| `clientes_pessoa_fisica.csv` | Clientes pessoa física |
| `clientes_pessoa_juridica.csv` | Clientes pessoa jurídica |
| `funcionarios.csv` | Funcionários |
| `veiculos.csv` | Veículos |
| `locacoes.csv` | Locações, devoluções e vistorias |
| `pagamentos.csv` | Pagamentos |

Execute a aplicação a partir do mesmo diretório para acessar os mesmos dados. Os arquivos são criados conforme necessários. Os cadastros de clientes do formato antigo são migrados automaticamente na primeira consulta; os originais são mantidos em pastas de backup dentro de `db`. Registros antigos de locação continuam acessíveis, embora possam não conter avaliações individuais de vistoria ou a diária contratada separadamente.
