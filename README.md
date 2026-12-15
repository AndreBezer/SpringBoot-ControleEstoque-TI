# Sistema de Gerenciamento de Estoque

API REST para gerenciar o estoque de equipamentos de T.I. de uma empresa. Cada item é controlado por marca, especificações, identificação (tag de patrimônio, apelido ou IMEI), status e funcionário responsável.

🚧 **Status:** em desenvolvimento. Este README é atualizado a cada nova funcionalidade.

## Tecnologias

- Java 25
- Spring Boot 4.2.0
- Spring Web MVC
- Spring Data JPA
- Banco de dados H2 (em arquivo, na pasta `data/`)
- Lombok
- Maven (wrapper incluso: `mvnw` / `mvnw.cmd`)

## Como executar

Pré-requisito: JDK 25 instalado.

```bash
# Linux / macOS
./mvnw spring-boot:run

# Windows
mvnw.cmd spring-boot:run
```

A API sobe em `http://localhost:8080`. O banco H2 é criado automaticamente em `./data/estoque` e as tabelas são geradas pelo Hibernate (`ddl-auto=update`). A pasta `data/` não é versionada.

## Funcionalidades

**Notebooks**
- [x] Entidade Notebook mapeada com JPA e enum de status (DISPONIVEL, EMPRESTADO, MANUTENCAO, DEFEITO)
- [x] Cadastro, listagem, busca por id, apelido, RAM e ROM
- [x] Empréstimo e devolução vinculados a um funcionário
- [x] Atualização de status e das especificações (apelido, RAM e ROM)
- [x] Remoção (bloqueada se estiver emprestado)

**Telefones**
- [x] Entidade Telefone com marca, modelo, IMEI único e status
- [x] Cadastro, listagem, busca por id, IMEI, marca e status
- [x] Empréstimo e devolução vinculados a um funcionário
- [x] Atualização de status e de dados (marca e modelo)
- [x] Remoção (bloqueada se estiver emprestado)

**Funcionários**
- [x] Cadastro, listagem e busca por id, crachá, setor e parte do nome
- [x] Atualização de nome, crachá e setor
- [x] Remoção (bloqueada se tiver notebook)

**Próximos passos**
- [ ] Tratamento de erros padronizado (404 / 409 / 400 em vez de 500)
- [ ] Histórico de movimentações (quem usou cada equipamento e quando)
- [ ] Validação com Bean Validation e DTOs de entrada no cadastro
- [ ] Novos tipos de equipamento (Chip, Computador, Monitor)
- [ ] Testes automatizados
- [ ] Documentação da API (Swagger/OpenAPI)

## Estrutura do projeto

```
src/main/java/com/bezer/Gerenciamento/de/Estoque/
├── GerenciamentoDeEstoqueApplication.java    # Classe principal
├── controller/
│   ├── NotebookController.java               # Endpoints de notebooks
│   ├── TelefoneController.java               # Endpoints de telefones
│   └── FuncionarioController.java            # Endpoints de funcionários
├── dto/
│   ├── AtualizarStatusRequest.java           # Status do notebook
│   ├── AtualizarEspecificacoesRequest.java   # Apelido, RAM e ROM
│   ├── AtualizarStatusTelefoneRequest.java   # Status do telefone
│   ├── AtualizarDadosTelefoneRequest.java    # Marca e modelo
│   └── AtualizarFuncionarioRequest.java      # Nome, crachá e setor
├── model/
│   ├── Notebook.java / StatusNotebook.java   # Entidade e enum de status
│   ├── Telefone.java / StatusTelefone.java   # Entidade e enum de status
│   └── Funcionario.java / SetorFuncionario.java
├── repository/
│   ├── NotebookRepository.java
│   ├── TelefoneRepository.java
│   └── FuncionarioRepository.java
└── service/
    ├── NotebookService.java                  # Regras de negócio
    ├── TelefoneService.java
    └── FuncionarioService.java
```

## Regras de negócio

- Todo equipamento cadastrado entra como `DISPONIVEL` e sem funcionário, independentemente do que for enviado no corpo da requisição.
- O status `EMPRESTADO` só é definido pela rota de empréstimo, que grava o funcionário responsável. O empréstimo só é permitido se o equipamento estiver `DISPONIVEL`.
- A devolução só é permitida se o equipamento estiver `EMPRESTADO` e libera o funcionário.
- Ao mudar o status de um equipamento emprestado para outro (ex.: `MANUTENCAO`), a ligação com o funcionário é desfeita.
- Não é possível excluir um equipamento emprestado nem um funcionário que possua notebook.
- Tag de patrimônio, apelido do computador, IMEI e crachá não podem se repetir.

## Notebooks

Base: `/Notebook`

| Campo | Coluna | Descrição |
|-------|--------|-----------|
| `marca` | `marca` | Marca do equipamento (máx. 30 caracteres) |
| `processador` | `processador` | Processador (máx. 30 caracteres) |
| `tagPatrimonio` | `tag_patrimonio` | Tag de patrimônio (única) |
| `apelidoComputador` | `apelido_computador` | Apelido do computador (único, obrigatório) |
| `memRam` | `mem_ram` | Memória RAM em GB (ex.: 16), maior que zero |
| `memRom` | `mem_rom` | Armazenamento em GB (ex.: 512), maior que zero |
| `status` | `status` | DISPONIVEL, EMPRESTADO, MANUTENCAO ou DEFEITO |

| Método | Rota | Descrição |
|--------|------|-----------|
| GET | `/Notebook` | Lista todos os notebooks |
| GET | `/Notebook/{id}` | Busca por id |
| GET | `/Notebook/apelido/{apelido}` | Busca por apelido do computador |
| GET | `/Notebook/ram/{gb}` | Lista notebooks com a RAM informada |
| GET | `/Notebook/rom/{gb}` | Lista notebooks com o armazenamento informado |
| POST | `/Notebook/add` | Cadastra um notebook |
| PUT | `/Notebook/{id}` | Atualiza o status |
| PUT | `/Notebook/{id}/emprestar/{funcionarioId}` | Empresta o notebook a um funcionário |
| PUT | `/Notebook/{id}/devolver` | Devolve o notebook e libera o funcionário |
| PUT | `/Notebook/{id}/especificacoes` | Atualiza apelido, RAM e ROM |
| DELETE | `/Notebook/{id}` | Remove um notebook |

### Exemplo de cadastro

`POST /Notebook/add`

```json
{
  "marca": "Dell",
  "processador": "Intel i5",
  "tagPatrimonio": "TI-001",
  "apelidoComputador": "NOTE-FINANCEIRO-01",
  "memRam": 16,
  "memRom": 512
}
```

### Exemplo de atualização de status

`PUT /Notebook/1`

```json
{
  "status": "MANUTENCAO"
}
```

### Exemplo de atualização de especificações

`PUT /Notebook/1/especificacoes`

```json
{
  "apelidoComputador": "NOTE-FINANCEIRO-01",
  "memRam": 32,
  "memRom": 1024
}
```

## Telefones

Base: `/Telefone`

| Campo | Coluna | Descrição |
|-------|--------|-----------|
| `marca` | `marca` | Marca (obrigatória, máx. 15 caracteres) |
| `modelo` | `modelo` | Modelo (obrigatório, máx. 30 caracteres) |
| `imei` | `imei` | IMEI (único, obrigatório, não muda depois de cadastrado) |
| `statusTelefone` | `status_telefone` | DISPONIVEL, EMPRESTADO, MANUTENCAO ou DEFEITO |

| Método | Rota | Descrição |
|--------|------|-----------|
| GET | `/Telefone` | Lista todos os telefones |
| GET | `/Telefone/{id}` | Busca por id |
| GET | `/Telefone/imei/{imei}` | Busca por IMEI |
| GET | `/Telefone/marca/{marca}` | Lista por marca |
| GET | `/Telefone/status/{status}` | Lista por status |
| POST | `/Telefone/add` | Cadastra um telefone |
| PUT | `/Telefone/{id}` | Atualiza o status |
| PUT | `/Telefone/{id}/emprestar/{funcionarioId}` | Empresta o telefone a um funcionário |
| PUT | `/Telefone/{id}/devolver` | Devolve o telefone e libera o funcionário |
| PUT | `/Telefone/{id}/dados` | Atualiza marca e modelo |
| DELETE | `/Telefone/{id}` | Remove um telefone |

### Exemplo de cadastro

`POST /Telefone/add`

```json
{
  "marca": "Samsung",
  "modelo": "Galaxy A54",
  "imei": "356938035643809"
}
```

### Exemplo de atualização de status

`PUT /Telefone/1`

```json
{
  "status": "DEFEITO"
}
```

## Funcionários

Base: `/Funcionario`

| Campo | Descrição |
|-------|-----------|
| `nome` | Nome (obrigatório, máx. 30 caracteres) |
| `cracha` | Número do crachá (opcional, mas único se informado) |
| `setorFuncionario` | TECNICO, PLANEJAMENTO, COMPRAS, RH ou ENGENHARIA |

| Método | Rota | Descrição |
|--------|------|-----------|
| GET | `/Funcionario` | Lista todos os funcionários |
| GET | `/Funcionario/{id}` | Busca por id (404 se não existir) |
| GET | `/Funcionario/cracha/{cracha}` | Busca por crachá (404 se não existir) |
| GET | `/Funcionario/setor/{setor}` | Lista por setor |
| GET | `/Funcionario/nome/{nome}` | Busca por parte do nome |
| POST | `/Funcionario/add` | Cadastra um funcionário |
| PUT | `/Funcionario/{id}` | Atualiza nome, crachá e setor |
| DELETE | `/Funcionario/{id}` | Remove um funcionário (não permitido se tiver notebook) |

### Exemplo de cadastro

`POST /Funcionario/add`

```json
{
  "nome": "Maria Souza",
  "cracha": 1001,
  "setorFuncionario": "PLANEJAMENTO"
}
```

### Exemplo de empréstimo

`PUT /Notebook/1/emprestar/1` (empresta o notebook 1 ao funcionário 1)

## Autor

**André Ribeiro**
- [LinkedIn](https://www.linkedin.com/in/andrebezer/)