# Locadora UEM.IA

Na raiz do projeto, compile e inicie o sistema (Java 11 ou superior):

```sh
javac -d out $(find br -name '*.java')
java -cp out br.uema.locadora.Views.MenuPrincipal
```

No menu principal, escolha **1 - Gerenciar clientes** para cadastrar, consultar pelo CPF ou CNPJ, listar, atualizar ou remover clientes. O documento pode ser informado com ou sem pontuação. Atualização e remoção usam o ID, mostrado após o cadastro e também na listagem. Para voltar ao menu principal, escolha **0**; para encerrar o sistema, escolha **10** no menu principal. As opções 2 a 9 do menu principal ainda não estão implementadas.

Os cadastros são salvos em `db/clientes_pessoa_fisica.csv` e `db/clientes_pessoa_juridica.csv`, com uma linha por cliente. Execute o sistema no mesmo diretório para recuperar os dados em sessões posteriores. Os arquivos individuais do formato anterior são migrados automaticamente na primeira consulta; os originais são mantidos em pastas de backup dentro de `db`.
