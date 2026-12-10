# Bikeshare | Programação 02
O objetivo do BIKESHARE é construir, como projeto da disciplina de Programação 02, a lógica de negócio completa de um sistema de bicicletas compartilhadas, acessada por uma Facade e validada por testes de aceitação automatizados sem qualquer camada de interface gráfica ou de persistência em banco de dados.

<p align="center">
  <img src="https://user-images.githubusercontent.com/91018438/204195385-acc6fcd4-05a7-4f25-87d1-cb7d5cc5c852.png" alt="animated" />
</p>

 ## Sobre o projeto

Assim como o WePayU tinha por propósito construir um sistema de folha de pagamento, o **BIKESHARE** tem por propósito construir um sistema de gerenciamento de um serviço de bicicletas compartilhadas (bike-sharing), no estilo dos sistemas usados em várias cidades brasileiras (ex.: Bike Itaú, Tembici).

O sistema mantém um cadastro de **usuários**, **estações** (pontos de retirada/devolução) e **bicicletas**. Um usuário retira uma bicicleta disponível em uma estação, usa-a por um período (um **aluguel**, também chamado de "corrida") e a devolve em qualquer estação com vaga livre. O sistema deve:

- Controlar a disponibilidade de bicicletas em cada estação (bicicletas presentes × vagas livres);
- Impedir a retirada de bicicletas indisponíveis (em uso, em manutenção) e de estações sem bicicletas;
- Impedir a devolução em estações sem vagas;
- Calcular o valor a cobrar por cada aluguel, de acordo com o **plano** do usuário (avulso ou assinante) e com a duração da corrida;
- Impedir que um usuário **inadimplente** (com pendências financeiras) faça uma nova retirada;
- Impedir que um usuário com um aluguel em andamento inicie um segundo aluguel simultâneo;
- Registrar o histórico de aluguéis de cada usuário e gerar relatórios (faturamento, bicicletas disponíveis/alugadas);
- Permitir desfazer/refazer operações (undo/redo);
- Rodar de forma **totalmente desacoplada de interface gráfica** — assim como no WePayU, só será implementada a lógica de negócio, acessada por uma **Façade** e validada por scripts de teste de aceitação (EasyAccept).

Está dentro do escopo: cadastro, consulta, alteração e remoção de usuários e estações; gestão de bicicletas convencionais e elétricas; retirada e devolução de bicicletas, com cálculo de tarifa; planos de tarifação avulso, assinante e planos customizados criados em tempo de execução; regras de bloqueio por inadimplência, estação cheia ou vazia e bicicleta indisponível; lançamento e conclusão de manutenção; relatórios de disponibilidade e faturamento; desfazer/refazer operações; e persistência do estado do sistema entre execuções.

Está fora do escopo: qualquer interface gráfica ou web, integração com um gateway de pagamento real, geolocalização	e qualquer forma de concorrência.		

## Glossário 

| Termo | Definição |
|---|---|
| **Usuário** | Pessoa cadastrada no sistema, identificada por um identificador único gerado automaticamente. Pode alugar bicicletas. |
| **Estação** | Ponto físico com um número fixo de vagas (`capacidade`), onde bicicletas ficam disponíveis para retirada e podem ser devolvidas. |
| **Bicicleta** | Veículo compartilhado, identificado unicamente, que pertence a uma estação enquanto não está em uso. |
| **Vaga** | Espaço disponível em uma estação para receber uma bicicleta. `vagas livres = capacidade − bicicletas presentes`. |
| **Aluguel (ou corrida)** | Período de uso de uma bicicleta por um usuário, do momento da retirada até a devolução. |
| **Plano** | Modalidade de cobrança contratada pelo usuário: *avulso* (paga por minuto/hora a cada corrida) ou *assinante* (paga mensalidade e tem franquia de minutos gratuitos). |
| **Tarifa** | Valor cobrado por um aluguel, calculado de acordo com o plano do usuário e a duração da corrida. |
| **Penalidade / taxa extra** | Cobrança adicional lançada sobre um usuário (ex.: atraso na devolução, dano à bicicleta, devolução fora da área de cobertura). Análoga à "taxa de serviço" do sindicato no WePayU. |
| **Inadimplência** | Situação de um usuário que possui pendências financeiras não quitadas; nesse estado, não pode iniciar novos aluguéis. |
| **Estado da bicicleta** | Condição operacional da bicicleta: disponível, em uso, em manutenção ou removida. |
| **Estado do aluguel** | Condição de uma corrida: em andamento, finalizada, cancelada ou expirada. |
| **Bicicleta convencional / elétrica** | Os dois tipos fixos de bicicleta suportados pelo sistema; a elétrica possui nível de bateria e cobrança adicional por minuto. |
| **Usuário pessoa física / jurídica** | Os dois tipos fixos de usuário; pessoa física se identifica por CPF, pessoa jurídica por CNPJ/razão social e pode ter fatura consolidada. |
| **Método de pagamento** | Forma pela qual o usuário paga suas cobranças: cartão, Pix ou saldo pré-carregado. |

---

## Como compilar e rodar os testes

Requisitos: Java 17 ou superior. Todos os comandos são executados na **raiz do repositório**.

```bash
# compilar
javac -encoding UTF-8 -cp lib/easyaccept.jar -d out $(find src -name "*.java")

# rodar todos os testes de aceitação (US1 a US16, inclusive os de persistência usX_1)
java -cp out:lib/easyaccept.jar Main          # no Windows, use ; no lugar de :

# rodar só até uma US (ex.: as do milestone 1, US1 a US9)
java -cp out:lib/easyaccept.jar Main 9

# rodar um teste específico
java -cp out:lib/easyaccept.jar easyaccept.EasyAccept br.ufal.ic.p2.bikeshare.Facade tests/us1.txt
```

O estado do sistema é salvo em `bikeshare_estado.ser` (ou no arquivo da chave `arquivoEstado`) ao executar
`encerrarSistema` e recarregado na próxima execução. Se esse arquivo estiver corrompido ou for de uma versão antiga do código, o sistema
avisa com erro em vez de começar vazio: basta apagá-lo.

## Configuração (tarifas e limites)

Os parâmetros de negócio têm valores padrão em `Configuracao.java` e podem ser trocados **sem mexer no
código**, criando um arquivo `bikeshare.properties` na raiz. Só é preciso informar as chaves que mudam:

```properties
tarifaMinutoAvulso=0.50
franquiaAssinante=60
excedenteAssinante=0.30
mensalidadePadraoAssinante=30
adicionalMinutoEletrica=0.20
bateriaMinima=15
carenciaMinutos=2
tempoMaximoMinutos=1440
penalidadeAtraso=10
arquivoEstado=bikeshare_estado.ser
```

Valores negativos ou não numéricos geram erro de configuração ao iniciar. As tarifas valem também para um
estado já salvo: ao recarregar, os planos avulso e assinante passam a seguir a configuração atual (a
mensalidade que cada usuário já contratou não muda).

## Organização do código

| Pacote | Responsabilidade |
|---|---|
| `Facade` | Ponto de entrada dos testes; só repassa cada chamada ao serviço do assunto |
| `sistema` | `Bikeshare` (monta o sistema, recarrega o estado, zera e encerra), `HistoricoDeComandos` (desfazer/refazer) e `ExecutorDeComandos` (executa cada alteração de forma atômica: se falhar, o estado volta ao anterior) |
| `repositorio` | Um repositório por entidade (guarda, encontra e gera os ids), o `EstadoSistema` que reúne todos e a `Persistencia` (salvar, carregar e copiar o estado com `Serializable`) |
| `servico` | Casos de uso por assunto: usuários, estações/bicicletas, aluguéis e planos |
| `servico.atributo` | Tabelas que ligam o nome de cada atributo dos comandos à leitura e formatação do valor |
| `modelo.*` | Entidades e regras: usuário, pagamento, plano, penalidade, estação, bicicleta, aluguel |
| `configuracao` | Parâmetros de tarifação e limites |
| `conversao` | Leitura e escrita de datas, números e valores monetários |
| `excecao.*` | Uma exceção por erro, organizadas por assunto, todas herdando de `BikeshareException` |

## Padrões de projeto

| Padrão | Onde | Para quê |
|---|---|---|
| Facade | `Facade` | Um único ponto de entrada para os testes; a lógica fica nos serviços e no modelo |
| State | `EstadoAluguel`, `EstadoBicicleta`, `EstadoUsuario` | Cada estado decide o que é permitido nele (devolver, retirar, lançar defeito, concluir manutenção, alugar) e para qual estado se vai |
| Memento | `ExecutorDeComandos`, `HistoricoDeComandos` | Uma cópia do estado antes de cada comando permite desfazer um comando que falhou e também o desfazer/refazer da US16 |
| Herança e polimorfismo | `Usuario`, `Bicicleta`, `MetodoPagamento`, `Penalidade` | Cada subclasse muda só o que é dela (documento, bateria e adicional, forma de cobrar, tipo de penalidade) |
