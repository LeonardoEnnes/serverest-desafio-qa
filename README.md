# Automação de testes da API ServeRest — Produtos

Suíte de testes de API do CRUD de produtos da [ServeRest](https://serverest.dev/)

## Sumário

- [Tecnologias](#tecnologias)
- [Pré-requisitos](#pré-requisitos)
- [Como executar](#como-executar)
- [Estrutura do projeto](#estrutura-do-projeto)
- [Arquitetura](#arquitetura)
- [Cobertura](#cobertura)
- [Validação de contrato](#validação-de-contrato)
- [Bug encontrado](#bug-encontrado)
- [Documentação dos casos de teste](#documentação-dos-casos-de-teste)

## Tecnologias

| Ferramenta | Função |
|---|---|
| Java 21 | Linguagem dos testes |
| Maven (com wrapper `mvnw`) | Build, dependências e execução |
| RestAssured 7.0.0 | Cliente HTTP e asserções sobre a resposta |
| JSON Schema Validator | Validação do contrato das respostas |
| TestNG 7.12.0 | Organização, execução e DataProviders |
| Hamcrest | Matchers para asserções legíveis |
| Lombok | Redução de código repetitivo nos modelos |
| Jackson | Serialização dos objetos de request |

## Pré-requisitos

- JDK 21
- Não é necessário instalar o Maven: o projeto usa o wrapper (`mvnw`/`mvnw.cmd`)

## Como executar

Na raiz do projeto:

```bash
./mvnw clean test
```

No Windows, use `mvnw.cmd clean test`.

## Estrutura do projeto

```text
src/test/java/com/db/serverest/
├── client/                  # Chamadas HTTP encapsuladas por recurso
│   ├── AuthClient.java      # POST /login
│   ├── ProdutoClient.java   # CRUD e listagem de /produtos
│   └── UsuarioClient.java   # POST e DELETE /usuarios
├── config/
│   └── BaseTest.java        # Setup da suíte, usuários, autenticação e limpeza
├── factory/                 # Massa de dados
│   ├── ProdutoFactory.java  # Produto válido e IDs inexistentes
│   └── UsuarioFactory.java  # Administrador e usuário comum
├── models/request/          # Objetos enviados nas requisições
│   ├── LoginRequest.java
│   ├── ProdutoRequest.java
│   └── UsuarioRequest.java
└── tests/produto/           # Cenários de teste, um arquivo por operação
    ├── ProdutoGetTest.java
    ├── ProdutoPostTest.java
    ├── ProdutoPutTest.java
    └── ProdutoDeleteTest.java

src/test/resources/
├── schemas/
│   ├── produto.json         # Contrato de um produto
│   └── produto-lista.json   # Contrato da listagem de produtos
└── testng.xml               # Suíte executada pelo Surefire
```

## Arquitetura

Dependências em um único sentido: **testes → clients e factories → models**.

- **`BaseTest`**: cria o administrador e o usuário comum da suíte, autentica ambos e remove os produtos criados após cada teste.
- **Clients**: encapsulam cada endpoint e retornam o `Response`. As asserções ficam nos testes.
- **Factories**: geram os dados. Os testes alteram só o campo que querem validar, com `toBuilder()`.
- **Models**: objetos enviados nas requisições. Não há model de resposta, pois as asserções usam os caminhos JSON e o schema.

## Cobertura

| Endpoint | Testes | O que valida |
|---|---|---|
| `GET /produtos` | `deveListarProdutosComSucesso`, `deveFiltrarProdutoPorNome` | Listagem com contrato, presença do produto criado e filtro por nome |
| `GET /produtos/{_id}` | `deveBuscarProdutoPorIdComSucesso`, `naoDeveEncontrarProdutoInexistente` | Busca por ID com contrato e valores, e retorno para ID inexistente |
| `POST /produtos` | `deveCadastrarProdutoComSucesso`, `naoDeveCadastrarProdutoComNomeDuplicado`, `naoDeveCadastrarProdutoComDadosInvalidos`, `naoDeveCadastrarProdutoSemAutenticacao`, `naoDeveCadastrarProdutoComUsuarioComum` | Cadastro válido, duplicidade, campos obrigatórios e limites, autenticação e autorização |
| `PUT /produtos/{_id}` | `deveAtualizarProdutoComSucesso`, `deveCriarProdutoQuandoPutComIdInexistente`, `naoDeveAtualizarProdutoComNomeDuplicado`, `naoDeveAtualizarProdutoSemAutenticacao`, `naoDeveAtualizarProdutoComUsuarioComum` | Atualização com persistência verificada, criação por ID inexistente, duplicidade, autenticação e autorização |
| `DELETE /produtos/{_id}` | `deveExcluirProdutoComSucesso`, `deveRetornarMensagemQuandoExcluirProdutoInexistente`, `naoDeveExcluirProdutoSemAutenticacao`, `naoDeveExcluirProdutoComUsuarioComum` | Exclusão com verificação posterior, ID inexistente, autenticação e autorização |

## Validação de contrato

Os corpos de sucesso dos endpoints de produto são validados por JSON Schema, em `src/test/resources/schemas/`:

- `produto.json`: confere os campos `nome`, `preco`, `descricao`, `quantidade` e `_id` (16 caracteres alfanuméricos), com tipos e limites mínimos.
- `produto-lista.json`: confere a estrutura da listagem e aplica o mesmo contrato a cada produto.

O schema valida formato e tipos. Os valores são conferidos separadamente, com asserções sobre o produto criado. As mensagens de erro (400, 401, 403) são validadas pelo campo `message`, e não pelo schema.

## Bug encontrado

| ID | Endpoint | Comportamento observado | Esperado | Situação |
|---|---|---|---|---|
| BUG-01 | `POST /produtos` | Aceita `descricao` com um único espaço e retorna 201 | 400 com `descricao não pode ficar em branco` | Teste `deveRejeitarDescricaoComEspacoUnico` mantido com `enabled = false` |