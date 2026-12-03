# One Piece - Gerenciador de Piratas

Projeto Java (POO + Swing + JDBC) para cadastrar piratas, distribuir Akuma no Mi e levar um time de até 3 piratas a um **combate por turnos**.

## O que o programa faz

- **Interface gráfica** (Swing) com 4 abas: Piratas, Akuma no Mi, Combate e Histórico.
- **Banco de dados**: tudo (piratas, frutas, golpes, histórico de combates) fica gravado via JDBC. Funciona com **H2** (arquivo local, não precisa instalar nada) ou **MySQL**.
- **Nome de pirata** no lugar da antiga "alcunha".
- **Função no bando**: Capitão, Combatente (espadachins e lutadores), Navegador e Médico.
- **Akuma no Mi** (Paramecia, Zoan e Logia), cada uma com um efeito próprio no combate. Uma fruta só pode ter um dono.
- **Ataques**: cada pirata tem de 1 a 4 golpes. Os golpes disponíveis dependem da função e da fruta. O Médico tem golpes de **cura e de dano**.
- **Combate por turnos**: você monta um time de até 3 piratas, escolhe o golpe e o alvo de cada um, e a tela mostra, ação por ação, quem agiu e quem foi afetado.
- Na primeira execução o banco recebe dados de exemplo: **12 Akuma no Mi, 43 golpes e 16 piratas**.

## Como executar

Requisitos: JDK 21+ e Maven (o IntelliJ já traz o Maven).

**Pelo IntelliJ:** abra a pasta `one-piece-gerenciador` como projeto Maven, aguarde baixar as dependências e execute `src/main/java/school/sptech/Main.java`.

**Pelo terminal:**

```bash
mvn package
java -jar target/one-piece-gerenciador.jar
```

### Escolhendo o banco (arquivo `db.properties`)

O padrão é `db.tipo=mysql`: o programa usa o **MySQL instalado na sua máquina** (`localhost:3306`, banco `onePiece`). O H2 (arquivo local em `dados/`) continua disponível com `db.tipo=h2`, só para testes sem MySQL.

Para usar o **MySQL**:

1. Tenha um servidor MySQL 8 ligado.
2. Em `src/main/resources/db.properties`, confira `mysql.usuario` e preencha `mysql.senha` com a senha do seu MySQL. (Dá para colocar uma cópia do arquivo na pasta onde o programa roda; ela tem prioridade.)
3. Abra o programa. O banco `onePiece` e as tabelas são criados automaticamente. O script `sql/script.sql` (cria o banco e as tabelas) também pode ser rodado à mão no MySQL Workbench.

Se a conexão falhar, o programa mostra uma mensagem explicando e fecha.

---

## Diagrama do projeto

### 1. Arquitetura em camadas

A tela nunca fala direto com o banco: ela usa os serviços e as classes de combate, e só os DAOs acessam o banco.

```mermaid
flowchart TD
    GUI["gui (Swing)<br/>JanelaPrincipal, PainelPiratas, PainelAkumas,<br/>PainelCombate, PainelHistorico, Dialogos"]
    SERV["servico<br/>GerenciadorPiratas, ServicoCombate"]
    COMB["combate<br/>Combate, Equipe, Lutador, IAInimiga"]
    DAO["dao (JDBC)<br/>PirataDAO, AkumaDAO, AtaqueDAO, CombateDAO,<br/>ConexaoBanco, CargaInicial"]
    MOD["modelo<br/>Pirata e subclasses, AkumaNoMi, Ataque, enums"]
    DB[("Banco de dados<br/>H2 ou MySQL")]

    GUI --> SERV
    GUI --> COMB
    SERV --> DAO
    SERV --> COMB
    DAO --> DB
    SERV --> MOD
    COMB --> MOD
    DAO --> MOD
```

### 2. Diagrama de classes: modelo

```mermaid
classDiagram
    class Pirata {
        <<abstract>>
        -Integer id
        -String nome
        -String nomePirata
        -String tripulacao
        -Integer vitorias
        -Double recompensaBase
        -AkumaNoMi akumaNoMi
        +definirAtaques(List~Ataque~)
        +calcularPoder()* Double
        +getFuncao()* Funcao
        +calcularPoderTotal() Double
        +calcularRecompensa() Double
        +calcularVidaMaxima() Integer
        +calcularAtaque() Double
        +calcularDefesa() Double
        +calcularVelocidade() Double
        +calcularBonusCura() Double
    }
    class Capitao {
        -Integer qtdTripulantes
        -Integer ilhasConquistadas
    }
    class Combatente {
        -Double forca
        -Integer tecnicas
    }
    class Navegador {
        -Integer rotasDescobertas
        -Integer climasDominados
    }
    class Medico {
        -Integer curasRealizadas
        -Integer doencasTratadas
    }
    class AkumaNoMi {
        -Integer id
        -String nome
        -TipoAkuma tipo
        -String descricao
        -Integer bonusPoder
    }
    class Ataque {
        -Integer id
        -String nome
        -TipoAtaque tipo
        -Integer poderBase
        -Integer precisao
        -Funcao funcao
        -AkumaNoMi akuma
        +podeSerUsadoPor(Pirata) boolean
    }
    class Funcao {
        <<enum>>
        CAPITAO
        COMBATENTE
        NAVEGADOR
        MEDICO
    }
    class TipoAkuma {
        <<enum>>
        PARAMECIA
        ZOAN
        LOGIA
    }
    class TipoAtaque {
        <<enum>>
        DANO
        CURA
    }
    Pirata <|-- Capitao
    Pirata <|-- Combatente
    Pirata <|-- Navegador
    Pirata <|-- Medico
    Pirata "1" --> "0..1" AkumaNoMi : come
    Pirata "1" --> "1..4" Ataque : conhece
    Ataque "*" --> "0..1" AkumaNoMi : exclusivo de
    Pirata --> Funcao
    AkumaNoMi --> TipoAkuma
    Ataque --> TipoAtaque
```

### 3. Diagrama de classes: combate, serviços e banco

```mermaid
classDiagram
    class GerenciadorPiratas {
        +listar()
        +cadastrar(Pirata)
        +atualizar(Pirata)
        +remover(String)
        +buscarPorNomePirata(String)
        +buscarMaisProcurado()
        +calcularRecompensaTotal()
        +calcularMediaPoder()
        +listarAkumasLivres()
        +listarAtaquesDisponiveis(Funcao, AkumaNoMi)
    }
    class ServicoCombate {
        +iniciar(List, List) Combate
        +finalizar(Combate) RegistroCombate
        +listarHistorico()
    }
    class Combate {
        +executarRodada(List~EscolhaAcao~) List~AcaoTurno~
        +terminou() boolean
        +getVencedora() Equipe
    }
    class Equipe {
        +getVivos()
        +estaDerrotada()
    }
    class Lutador {
        -int vidaMaxima
        -int vidaAtual
        +receberDano(int)
        +curar(int)
        +estaVivo()
    }
    class IAInimiga {
        +escolher(Lutador, Equipe, Equipe) EscolhaAcao
    }
    class EscolhaAcao {
        <<record>>
        Lutador autor
        Ataque ataque
        Lutador alvo
    }
    class AcaoTurno {
        <<record>>
        TipoResultado resultado
        int valor
        int vidaAlvoApos
        String descricao
    }
    class PirataDAO
    class AkumaDAO
    class AtaqueDAO
    class CombateDAO
    class ConexaoBanco
    GerenciadorPiratas --> PirataDAO
    GerenciadorPiratas --> AkumaDAO
    GerenciadorPiratas --> AtaqueDAO
    ServicoCombate --> Combate
    ServicoCombate --> CombateDAO
    ServicoCombate --> PirataDAO
    Combate --> Equipe
    Combate --> IAInimiga
    Combate ..> EscolhaAcao
    Combate ..> AcaoTurno
    Equipe "1" o-- "1..3" Lutador
    PirataDAO --> ConexaoBanco
    AkumaDAO --> ConexaoBanco
    AtaqueDAO --> ConexaoBanco
    CombateDAO --> ConexaoBanco
```

### 4. Banco de dados

```mermaid
erDiagram
    AKUMA_NO_MI |o--o| PIRATA : "pertence a (0 ou 1 dono)"
    AKUMA_NO_MI ||--o{ ATAQUE : "golpes exclusivos"
    PIRATA ||--o{ PIRATA_ATAQUE : conhece
    ATAQUE ||--o{ PIRATA_ATAQUE : "e conhecido por"

    AKUMA_NO_MI {
        int id PK
        string nome UK
        string tipo
        string descricao
        int bonus_poder
    }
    ATAQUE {
        int id PK
        string nome UK
        string tipo
        int poder_base
        int precisao
        string funcao
        int akuma_id FK
        string descricao
    }
    PIRATA {
        int id PK
        string funcao
        string nome
        string nome_pirata UK
        string tripulacao
        int vitorias
        double recompensa_base
        double atributo_1
        double atributo_2
        int akuma_id FK
    }
    PIRATA_ATAQUE {
        int pirata_id PK
        int ataque_id PK
    }
    COMBATE {
        int id PK
        timestamp data_hora
        string equipe_jogador
        string equipe_inimiga
        string vencedor
        int rodadas
        string registro
    }
```

Os campos `atributo_1` e `atributo_2` guardam os dois dados específicos de cada função: tripulantes e ilhas (Capitão), força e técnicas (Combatente), rotas e climas (Navegador), curas e doenças (Médico). A tabela `combate` guarda só nomes em texto, então remover um pirata não apaga o histórico.

### 5. Como uma rodada acontece

```mermaid
sequenceDiagram
    participant J as Jogador
    participant P as PainelCombate
    participant C as Combate
    participant I as IAInimiga
    J->>P: escolhe golpe e alvo de cada pirata
    J->>P: clica em Executar turno
    P->>C: executarRodada(escolhas)
    C->>I: escolher() para cada inimigo vivo
    C->>C: ordena as ações por velocidade
    loop cada ação, na ordem
        C->>C: precisão, esquiva, dano ou cura
    end
    C-->>P: lista de AcaoTurno
    loop uma ação a cada 1,3 s
        P->>P: destaca quem agiu, atualiza a vida do alvo e escreve no relato
    end
    P->>C: terminou()?
    alt acabou
        P->>P: ServicoCombate.finalizar() grava o histórico e dá +1 vitória aos vencedores
    else continua
        P->>J: libera as ordens da próxima rodada
    end
```

---

## Regras e fórmulas

**Poder da função** (como na versão anterior)
- Capitão: `(tripulantes × 2) + (ilhas × 10)`
- Combatente: `(força × 0,7) + (técnicas × 5)`
- Navegador: `(rotas × 8) + (climas × 12)`
- Médico: `(curas × 2) + (doenças × 10)`

**Poder total** = poder da função + bônus de poder da Akuma no Mi (se tiver).

**Recompensa** = `recompensa base + (poder total × 100.000) + (vitórias × 500.000)`

**Atributos de combate**
- Vida máxima: `80 + (poder total × 2) + (vitórias × 4)`, com +15% se a fruta for Zoan.
- Ataque: `poder total × 0,5`. Defesa: `poder total × 0,15`.
- Velocidade: `10 + vitórias` (o Navegador soma também as rotas descobertas).
- Bônus de cura (só Médico): `curas + (doenças × 2)`.

**Efeito de cada tipo de Akuma no Mi**
- Paramecia: +10% de dano em todos os golpes.
- Zoan: +15% de vida máxima.
- Logia: 20% de chance de esquivar de golpes de dano.

**Uma ação**
1. A rodada executa as ações em ordem de velocidade (empate é sorteado). Quem já caiu antes de agir perde a vez.
2. Se o alvo já caiu, o golpe vai para outro alvo vivo do mesmo lado.
3. O golpe acerta se o sorteio de 0 a 99 for menor que a precisão. Senão: "errou".
4. Dano: `(poder do golpe + ataque do autor) × bônus Paramecia × crítico (10% de chance, ×1,5) × variação de 0,9 a 1,1 − defesa do alvo`, no mínimo 1. Antes disso, um alvo Logia pode esquivar.
5. Cura: `(poder do golpe + bônus de cura) × variação de 0,9 a 1,1`, sem passar da vida máxima.
6. O combate acaba quando um time inteiro cai (ou empata após 100 rodadas). Cada pirata do time vencedor ganha **+1 vitória**, o que aumenta a recompensa dele. Em caso de empate, ninguém ganha vitória.

**O time inimigo** (computador) cura o aliado mais ferido quando está abaixo de 35% da vida (ou 55%, com 60% de chance) e tem golpe de cura. Se só tiver golpes de cura, sempre cura. Senão, sorteia um golpe de dano favorecendo os mais fortes e precisos, e mira no inimigo com menos vida (60%) ou num alvo aleatório.

**Validações**
- Nome, nome de pirata e tripulação são obrigatórios; vitórias e quantidades não podem ser negativas; força de 0 a 100; recompensa base não pode ser negativa.
- O nome de pirata não pode repetir (sem diferenciar maiúsculas de minúsculas).
- Cada pirata tem de 1 a 4 golpes, sem repetir, e só golpes permitidos para a função dele (ou para a fruta dele).
- Uma Akuma no Mi só pode ter um dono.
- Cada time tem de 1 a 3 piratas, sem repetição, e o mesmo pirata não pode estar nos dois times.

---

## Estrutura de pastas

```
one-piece-gerenciador/
├── pom.xml
├── README.md
└── src/main/
    ├── resources/
    │   ├── db.properties        configuração do banco
    │   └── schema.sql           criação das tabelas
    └── java/school/sptech/
        ├── Main.java
        ├── modelo/              Pirata, Capitao, Combatente, Navegador, Medico,
        │                        AkumaNoMi, Ataque, Funcao, TipoAkuma, TipoAtaque, RegistroCombate
        ├── exceptions/          8 exceções próprias
        ├── dao/                 ConexaoBanco, PirataDAO, AkumaDAO, AtaqueDAO, CombateDAO, CargaInicial
        ├── servico/             GerenciadorPiratas, ServicoCombate
        ├── combate/             Combate, Equipe, Lutador, IAInimiga, EscolhaAcao, AcaoTurno, TipoResultado
        └── gui/                 telas Swing
```

---

## Como construir este projeto do zero

A ordem importa: cada etapa só usa o que a anterior já criou, então dá para compilar e conferir a cada passo. Abaixo, para cada classe: o que ela guarda e quais funções precisa ter.

### Etapa 0 - Projeto

1. Crie um projeto Maven com JDK 21, grupo `school.sptech`.
2. Adicione as dependências do driver H2 e do driver MySQL (e, se quiser gerar o `.jar`, o plugin shade apontando para a classe `Main`).
3. Crie os pacotes: `modelo`, `exceptions`, `dao`, `servico`, `combate`, `gui`. Crie também a pasta `resources`.

### Etapa 1 - Exceções (pacote `exceptions`)

Todas herdam de `RuntimeException` e recebem só uma mensagem (a de banco recebe mensagem e causa):
`DadoInvalidoException`, `RecompensaInvalidaException`, `PirataNaoEncontradoException`, `NomePirataJaCadastradoException`, `AtaqueInvalidoException`, `AkumaJaEmUsoException`, `EquipeInvalidaException` e `BancoDadosException`.

### Etapa 2 - Enums (pacote `modelo`)

- **`Funcao`**: Capitão, Combatente, Navegador, Médico. Cada valor guarda o texto de exibição e os rótulos dos dois atributos específicos (a tela usa isso para trocar os nomes dos campos).
- **`TipoAkuma`**: Paramecia, Zoan, Logia. Cada valor guarda o texto, a descrição do efeito e os três números do efeito (bônus de dano, bônus de vida, chance de esquiva).
- **`TipoAtaque`**: Dano e Cura.

### Etapa 3 - Classes do modelo

**`AkumaNoMi`**
- Guarda: id, nome, tipo, descrição, bônus de poder (0 a 100).
- Funções: getters; setters que validam (nome não vazio, tipo obrigatório, bônus entre 0 e 100); `toString` mostrando nome e tipo.

**`Ataque`**
- Guarda: id, nome, tipo (dano ou cura), poder base (1 a 200), precisão (1 a 100), função exigida (opcional), Akuma no Mi exigida (opcional), descrição.
- Funções: getters; setters validando; **`podeSerUsadoPor(pirata)`**: se o golpe é de uma fruta, só vale para quem tem aquela fruta; senão, vale se não exige função ou se a função bate; `toString` no formato "Nome — Tipo poder (precisão%)".

**`Pirata`** (abstrata)
- Guarda: id, nome, nome de pirata, tripulação, vitórias, recompensa base, Akuma no Mi (opcional) e a lista de ataques (máximo 4).
- Funções comuns:
  - getters e setters que validam (nome, nome de pirata e tripulação não vazios; vitórias e recompensa não negativas);
  - **`definirAtaques(lista)`**: recusa mais de 4, ataque repetido e ataque que `podeSerUsadoPor` não aprova. Sempre defina a fruta antes dos ataques;
  - **`calcularPoderTotal`**: poder da função + bônus da fruta;
  - **`calcularRecompensa`**, **`calcularVidaMaxima`**, **`calcularAtaque`**, **`calcularDefesa`**, **`calcularVelocidade`**, **`calcularBonusCura`** (esta última devolve 0 por padrão);
  - `toString` com nome, nome de pirata, função, fruta, tripulação, poder e recompensa.
- Funções abstratas, que cada subclasse implementa: **`calcularPoder`** e **`getFuncao`**.

**`Capitao`**, **`Combatente`**, **`Navegador`**, **`Medico`** (herdam de `Pirata`)
- Cada uma guarda os dois atributos da sua função, com getters e setters que validam (nunca negativos; a força do Combatente vai de 0 a 100).
- Cada uma implementa `calcularPoder` com a sua fórmula e `getFuncao` devolvendo o valor certo do enum.
- Só o **Navegador** sobrescreve `calcularVelocidade` (soma as rotas) e só o **Médico** sobrescreve `calcularBonusCura`.

**`RegistroCombate`**: registro simples (id, data e hora, time do jogador, time inimigo, vencedor, rodadas, relato).

### Etapa 4 - Banco de dados

**`schema.sql`** (em `resources`): cria, só se não existirem, as tabelas `akuma_no_mi`, `ataque`, `pirata`, `pirata_ataque` e `combate`, como no diagrama da seção 4. Pontos importantes:
- `nome_pirata` é único;
- `akuma_id` em `pirata` é único (uma fruta, um dono);
- `pirata_ataque` apaga as linhas do pirata quando ele é removido;
- escreva em SQL que funcione nos dois bancos (`AUTO_INCREMENT`, `VARCHAR`, `DOUBLE`, `TEXT`).

**`db.properties`** (em `resources`): tipo do banco (h2 ou mysql) e, para cada um, URL, usuário e senha. A URL do H2 usa `MODE=MySQL` para aceitar o mesmo SQL.

**`ConexaoBanco`**
- **`abrir`**: lê o `db.properties` (primeiro o da pasta onde o programa roda, depois o de dentro do projeto) e devolve uma conexão; se falhar, lança `BancoDadosException`.
- **`inicializar`**: lê o `schema.sql`, separa os comandos pelo `;` e executa um a um.

**`AkumaDAO`**: `inserir`, `listarTodos`, `listarLivres` (frutas sem dono), `buscarPorNome`, `existePorNome`, `contar`, `estaEmUso(idDaFruta, pirataAIgnorar)`.

**`AtaqueDAO`**: `inserir`, `listarTodos`, `listarDisponiveis(função, fruta)` (os golpes que aquela combinação pode aprender), `buscarPorNome`, `contar`.

**`PirataDAO`**
- `inserir` e `atualizar`: gravam o pirata e a lista de ataques dele **na mesma transação** (apagam os vínculos antigos e inserem os novos). Se a fruta já tiver dono, traduzem o erro do banco para `AkumaJaEmUsoException`.
- `remover(id)`.
- `listarTodos`: busca piratas, frutas e vínculos, e monta cada objeto na subclasse certa de acordo com a coluna `funcao`, preenchendo `atributo_1` e `atributo_2`.
- `buscarPorNomePirata`, `existeNomePirata(nome, idAIgnorar)`, `contar`.

**`CombateDAO`**: `registrar(...)` grava um combate e `listar` devolve o histórico do mais novo para o mais antigo.

**`CargaInicial`**: `executarSePrimeiraVez`. Só age se as tabelas de frutas e golpes estiverem vazias. Grava as frutas, depois os golpes (que dependem das frutas) e por último os piratas, ligando a cada um sua fruta e seus ataques.

### Etapa 5 - Serviços

**`GerenciadorPiratas`**: é aqui que ficam as regras de negócio do cadastro.
- `listar`, `cadastrar`, `atualizar`, `remover` (por nome de pirata ou pelo objeto), `buscarPorNomePirata` (lança `PirataNaoEncontradoException`).
- `buscarMaisProcurado`, `calcularRecompensaTotal`, `calcularMediaPoder`, `getPiratasPorFuncao`.
- `listarAkumas`, `listarAkumasLivres`, `cadastrarAkuma`, `listarAtaquesDisponiveis`.
- Uma função privada de validação, chamada por `cadastrar` e `atualizar`: nome de pirata repetido, fruta que já tem dono e quantidade de ataques fora de 1 a 4.

**`ServicoCombate`**
- `iniciar(piratasDoJogador, piratasInimigos)`: monta as duas equipes e devolve o combate.
- `finalizar(combate)`: dá +1 vitória aos vencedores, salva os piratas e grava o combate no histórico.
- `listarHistorico`.

### Etapa 6 - Combate (pacote `combate`)

**`Lutador`**: envolve um pirata durante a luta, sem mexer no cadastro. Guarda a vida máxima (calculada pelo pirata) e a vida atual. Funções: `estaVivo`, `receberDano` e `curar` (ambas devolvem o valor realmente aplicado, sem passar de zero nem do máximo), `getNome` e `getAtaques`.

**`Equipe`**: recebe um nome e uma lista de 1 a 3 piratas. Recusa lista vazia, mais de 3, pirata repetido e pirata sem ataques. Funções: `getLutadores`, `getVivos`, `estaDerrotada`, `contem`, `nomesDosLutadores`.

**`TipoResultado`** (enum): dano, cura, errou, esquivou.

**`EscolhaAcao`** (registro): quem age, qual golpe e qual alvo.

**`AcaoTurno`** (registro): rodada, autor, alvo, golpe, resultado, valor, se foi crítico, **vida do alvo depois da ação** (é isso que permite à tela animar a barra passo a passo) e o texto que descreve o que aconteceu.

**`IAInimiga`**: **`escolher(autor, aliados, inimigos)`** decide o golpe e o alvo de um inimigo, conforme descrito em "Regras e fórmulas".

**`Combate`**
- Construtor: recebe as duas equipes e recusa o mesmo pirata nos dois lados.
- **`executarRodada(escolhasDoJogador)`**: valida as escolhas (uma por pirata vivo, golpe que o pirata conhece, alvo preenchido), pede as escolhas do inimigo à IA, ordena todas por velocidade, executa uma a uma e devolve a lista de `AcaoTurno`. Também escreve o relato.
- Funções privadas: uma que resolve uma ação (troca de alvo se ele já caiu, testa a precisão), uma que aplica dano (esquiva Logia, bônus Paramecia, crítico, variação, defesa) e uma que aplica cura.
- Públicas de consulta: `terminou`, `getVencedora`, `getRodada`, `getRegistro`, `getEquipeJogador`, `getEquipeInimiga`.
- Dica: receba um gerador de números aleatórios no construtor (com sorteio padrão), assim dá para testar com um resultado repetível.

### Etapa 7 - Interface gráfica (pacote `gui`)

As telas usam os serviços (e, no combate, as classes do pacote `combate`); nenhuma fala com o banco.

- **`Atualizavel`**: interface com a função `atualizar`. Os painéis a implementam e a janela chama quando a aba é aberta.
- **`Tema`**: cores, fontes e o visual da janela; funções para criar títulos e botões padronizados.
- **`Dialogos`**: funções para mostrar erro (usando a mensagem da exceção), aviso e confirmação.
- **`Formato`**: mostra dinheiro e decimais no padrão brasileiro e lê números digitados (aceita "1.500.000,50"), lançando `DadoInvalidoException` com o nome do campo se o texto não for número.
- **`PainelPiratas`**: tabela de piratas, campo de busca por nome de pirata, botões Novo, Editar e Remover, ficha detalhada do pirata selecionado e resumo no rodapé (quantidade, recompensa total, média de poder, mais procurado).
- **`DialogoPirata`**: formulário de cadastro e edição.
  - Escolher a função troca os rótulos dos dois campos específicos.
  - Escolher a função e a fruta recarrega a lista de golpes disponíveis. Se a fruta mudar, os golpes que dependiam da fruta antiga saem da seleção.
  - Ao editar, a função do pirata não pode ser trocada.
  - Uma lista de caixas de seleção impede marcar mais de 4 golpes.
  - Ao salvar, monta a subclasse certa conforme a função, define fruta e ataques e chama o serviço; qualquer erro vira uma mensagem na tela sem fechar o formulário.
- **`PainelAkumas`** e **`DialogoAkuma`**: lista de frutas com o dono de cada uma e formulário para cadastrar uma nova.
- **`CartaLutador`**: cartão de um pirata na batalha, com nome, função, fruta, barra de vida desenhada à mão (verde, amarela ou vermelha), texto do último efeito ("-54", "+60", "ERROU!", "ESQUIVOU!", "DERROTADO") e borda colorida de destaque.
- **`PainelCombate`**: tem duas telas.
  - *Montagem*: três seletores para o seu time e três para o inimigo (cada um mostra vida, ataque, defesa e velocidade do pirata escolhido), botão **Sortear time inimigo** e botão **Iniciar combate**.
  - *Batalha*: cartões dos dois times, uma linha de ordens por pirata (golpe + alvo; golpes de cura listam aliados, golpes de dano listam inimigos), botão **Executar turno** e o relato do combate. Ao executar, um temporizador mostra uma ação por vez (borda dourada em quem agiu, vermelha ou verde em quem foi afetado, barra de vida atualizada, linha nova no relato). Ao fim da animação, ou prepara a próxima rodada ou encerra o combate, chama `finalizar` e mostra o resultado. Há também os botões Abandonar e Novo combate.
  - Classes internas: uma para a linha de ordens e outra para o seletor de pirata.
- **`PainelHistorico`**: tabela dos combates já feitos e, ao selecionar um, o relato completo.
- **`JanelaPrincipal`**: janela com faixa de título e as quatro abas; ao trocar de aba chama `atualizar` no painel aberto.
- **`Main`** (pacote raiz): define o idioma pt-BR, aplica o tema, chama `ConexaoBanco.inicializar` e `CargaInicial.executarSePrimeiraVez` (se falhar, mostra o erro e fecha) e abre a janela.

### Etapa 8 - Conferência final

1. Abra o programa com o banco vazio: devem aparecer 16 piratas.
2. Tente cadastrar um pirata com nome de pirata repetido, com uma fruta que já tem dono, com 5 golpes e com um golpe de outra função: tudo deve ser recusado com mensagem clara.
3. Monte um time com o Médico e use um golpe de cura num aliado ferido.
4. Termine um combate: o histórico deve ganhar uma linha e os vencedores devem ter +1 vitória.
5. Feche e abra de novo: os dados continuam lá.

---

## Observações

- A interface de linha de comando (`Main` antigo com menu de texto) foi substituída pela interface gráfica.
- Os dados de exemplo (frutas, golpes e piratas) foram escritos à mão, a partir do que eu conheço da obra, e não vêm de uma API. Se quiser mais dados, o caminho é criar um importador que chame uma API de One Piece e grave pelos DAOs.
- O modo MySQL e o `mvn package` (jar único) não foram testados no ambiente onde o projeto foi gerado; o H2 e a interface gráfica foram testados.
- O projeto usa `Double` conforme a proposta didática; em um sistema financeiro real seria preferível `BigDecimal`.
- Os personagens, golpes e números são fictícios e servem apenas para fins acadêmicos.
