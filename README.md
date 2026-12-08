# SmartBusão — Persistência Poliglota Orientada a Agregados

Projeto da disciplina **Banco de Dados II** (IFPB - Campus Santa Rita) implementando a **Aplicação Verde (Linhas de ônibus inteligentes)** com arquitetura de persistência poliglota utilizando **MongoDB** e **Riak KV** em Java com Gradle.

**Integrantes:**
* José Willian Padilha de Lima da Silva
* [Nome do(a) integrante da dupla]

---

## Arquitetura de Dados

O sistema divide o domínio em **4 agregados** distribuídos conforme os requisitos de consistência, disponibilidade, durabilidade e padrão de acesso:

| Agregado | Banco NoSQL | Papel na Aplicação |
| :--- | :--- | :--- |
| **`LinhaOnibus`** | MongoDB | Cadastro de linhas, ônibus alocados, paradas georreferenciadas e horários previstos. Otimizado para leitura massiva por número (índice único) e nome (índice textual). |
| **`RegistroAuditoriaParada`** | MongoDB | Registro histórico (*append-only*) de paradas detectadas pelo GPS do ônibus para auditoria de cumprimento de horários. |
| **`TelemetriaOnibus`** | Riak KV | Posição GPS em tempo real e contagem diária de embarques/desembarques por ônibus, sem exigência de durabilidade. Prioriza baixa latência e alta disponibilidade (`W=1`, `R=1`). |
| **`PassageirosLinhaDia`** | MongoDB | Visão materializada atualizada incrementalmente (`$inc` atômico com `upsert`) para consulta rápida do total de passageiros que entraram em uma linha em determinado dia. |

---

## Tecnologias Utilizadas

* **Java 21** + **Gradle (Kotlin DSL)**
* **MongoDB 7** (`localhost:27017`, banco `smartbus_db`)
* **Riak KV** (`127.0.0.1:8087` Protobuf / `8098` HTTP, bucket `telemetria_onibus`)
* **Docker** e **Docker Compose**

---

## Estrutura do Projeto

```text
src/main/java/org/example/
├── Main.java
├── cli/
│   └── TerminalMenu.java
├── config/
│   ├── MongoConfig.java
│   └── RiakConfig.java
├── model/
│   ├── Coordenada.java
│   ├── LinhaOnibus.java
│   ├── ParadaProgramada.java
│   ├── PassageirosLinhaDia.java
│   ├── RegistroAuditoriaParada.java
│   └── TelemetriaOnibus.java
├── repository/
│   ├── AuditoriaParadaRepository.java
│   ├── LinhaOnibusRepository.java
│   ├── PassageirosLinhaDiaRepository.java
│   ├── TelemetriaOnibusRepository.java
│   ├── mongo/
│   │   ├── MongoAuditoriaParadaRepository.java
│   │   ├── MongoLinhaOnibusRepository.java
│   │   └── MongoPassageirosLinhaDiaRepository.java
│   └── riak/
│       └── RiakTelemetriaOnibusRepository.java
└── service/
    ├── AuditoriaService.java
    ├── LinhaOnibusService.java
    └── TelemetriaService.java
```

## Como Executar
### Pré-requisitos
- Docker e Docker Compose em execução
- JDK 21 (ou superior)

### 1. Subir os bancos de dados
   Na raiz do projeto, execute:
```
docker compose up -d
```
Aguarde cerca de 15 a 20 segundos para o Riak KV concluir a inicialização. Para confirmar que está pronto:

```
curl http://localhost:8098/ping
```
A resposta esperada é OK.

### 2. Executar a aplicação
   Linux / macOS / Git Bash:
   
```
./gradlew run --console=plain
```

Windows (PowerShell):
```
[Console]::OutputEncoding = [System.Text.Encoding]::UTF8
.\gradlew.bat run --console=plain
```

### 3. Encerrar os containers após o uso

```
docker compose down
```

## Funcionalidades do Menu de Terminal
- Cadastrar nova linha de ônibus (Escrita: MongoDB)

- Atualizar paradas/horários de uma linha (Leitura/Escrita: MongoDB)

- Consultar horários por número da linha (Leitura: MongoDB)

- Consultar horários por nome da linha (Leitura: MongoDB)

- Registrar parada para auditoria (GPS do ônibus) (Validação + Escrita: MongoDB)

- Auditar cumprimento de horários por linha e data (Leitura cruzada: MongoDB)

- Atualizar telemetria em tempo real (GPS + passageiros) (Escrita: Riak KV + incremento na visão materializada no MongoDB)

- Consultar localização e lotação atual de um ônibus (Leitura: Riak KV)

- Consultar total de passageiros que entraram numa linha/dia (Leitura: MongoDB)

- Popular dados de demonstração (Seed) (Cria a linha 510 e o ônibus BUS-510A nos dois bancos para teste imediato)