# Cenários de teste — API de Produtos

Documento de referência dos casos de teste automatizados da suíte de produtos. Cada ID corresponde a um cenário, e a coluna **Teste** indica o método que o implementa.

**Legenda de status**
- ✅ Automatizado
- ⚠️ Automatizado, mas desabilitado por defeito conhecido

---

## GET /produtos (listagem)

| ID | Cenário | Entrada | Resultado esperado | Teste |
|---|---|---|---|---|
| GET-01 | Listar produtos sem filtros | Produto criado pelo administrador | 200; corpo segue `produto-lista.json`; `quantidade > 0`; lista contém o `_id` e o `nome` criados | `ProdutoGetTest.deveListarProdutosComSucesso` ✅ |
| GET-02 | Filtrar produtos por nome | `nome` exato de um produto criado | 200; `quantidade = 1`; primeiro item tem o `_id` e o `preco` esperados | `ProdutoGetTest.deveFiltrarProdutoPorNome` ✅ |

## GET /produtos/{_id} (busca por ID)

| ID | Cenário | Entrada | Resultado esperado | Teste |
|---|---|---|---|---|
| GET-03 | Buscar produto existente | `_id` de produto criado | 200; corpo segue `produto.json`; `_id`, `nome`, `preco`, `descricao` e `quantidade` iguais aos enviados | `ProdutoGetTest.deveBuscarProdutoPorIdComSucesso` ✅ |
| GET-04 | Buscar produto com ID inexistente | ID de 16 caracteres que não existe | 400; campo `message` presente | `ProdutoGetTest.naoDeveEncontrarProdutoInexistente` ✅ |

> **Atenção:** o GET-04 confere apenas que existe um `message`. Confirme a mensagem exata no Swagger e, se quiser, use `equalTo` no teste e registre o texto aqui.

## POST /produtos (cadastro)

| ID | Cenário | Entrada | Resultado esperado | Teste |
|---|---|---|---|---|
| POST-01 | Cadastrar produto válido com administrador | Produto válido, nome único | 201; `message = "Cadastro realizado com sucesso"`; `_id` presente | `ProdutoPostTest.deveCadastrarProdutoComSucesso` ✅ |
| POST-02 | Cadastrar produto com nome já existente | Mesmo payload do POST-01, enviado duas vezes | Primeiro envio: 201. Segundo: 400; `message = "Já existe produto com esse nome"` | `ProdutoPostTest.naoDeveCadastrarProdutoComNomeDuplicado` ✅ |
| POST-03 | Cadastrar produto com campo ausente ou inválido | Um campo por vez inválido (ver tabela abaixo) | 400; mensagem do campo igual à esperada | `ProdutoPostTest.naoDeveCadastrarProdutoComDadosInvalidos` ✅ |
| POST-04 | Cadastrar produto sem token | Produto válido, sem header `Authorization` | 401; `message` contém "Token de acesso" | `ProdutoPostTest.naoDeveCadastrarProdutoSemAutenticacao` ✅ |
| POST-05 | Cadastrar produto com usuário comum | Produto válido, token de usuário não administrador | 403; `message = "Rota exclusiva para administradores"` | `ProdutoPostTest.naoDeveCadastrarProdutoComUsuarioComum` ✅ |
| BUG-01 | Cadastrar produto com descrição de um único espaço | `descricao = " "` | Esperado: 400 com `descricao não pode ficar em branco`. Atual: 201 | `ProdutoPostTest.deveRejeitarDescricaoComEspacoUnico` ⚠️ |

**Casos do POST-03**

| Campo | Entrada | Mensagem esperada |
|---|---|---|
| nome | `null` | `nome é obrigatório` |
| nome | `"   "` (somente espaços) | `nome não pode ficar em branco` |
| preco | `null` | `preco é obrigatório` |
| descricao | `null` | `descricao é obrigatório` |
| quantidade | `null` | `quantidade é obrigatório` |
| quantidade | `-10` | `quantidade deve ser maior ou igual a 0` |

## PUT /produtos/{_id} (atualização)

| ID | Cenário | Entrada | Resultado esperado | Teste |
|---|---|---|---|---|
| PUT-01 | Atualizar produto existente | Produto criado, com nome, preço e quantidade alterados | 200; `message = "Registro alterado com sucesso"`; GET posterior retorna os novos valores e segue `produto.json` | `ProdutoPutTest.deveAtualizarProdutoComSucesso` ✅ |
| PUT-02 | Atualizar com ID inexistente | `ProdutoFactory.idInexistente()` e produto válido | 201; `message = "Cadastro realizado com sucesso"`; novo `_id` presente | `ProdutoPutTest.deveCriarProdutoQuandoPutComIdInexistente` ✅ |
| PUT-03 | Atualizar para nome já existente em outro produto | Produto B recebe o nome do produto A | 400; `message = "Já existe produto com esse nome"` | `ProdutoPutTest.naoDeveAtualizarProdutoComNomeDuplicado` ✅ |
| PUT-04 | Atualizar sem token | ID qualquer, sem header `Authorization` | 401; `message` contém "Token de acesso" | `ProdutoPutTest.naoDeveAtualizarProdutoSemAutenticacao` ✅ |
| PUT-05 | Atualizar com usuário comum | ID qualquer, token de usuário não administrador | 403; `message = "Rota exclusiva para administradores"` | `ProdutoPutTest.naoDeveAtualizarProdutoComUsuarioComum` ✅ |

## DELETE /produtos/{_id} (exclusão)

| ID | Cenário | Entrada | Resultado esperado | Teste |
|---|---|---|---|---|
| DEL-01 | Excluir produto existente | `_id` de produto criado | 200; `message = "Registro excluído com sucesso"`; GET posterior retorna 400 | `ProdutoDeleteTest.deveExcluirProdutoComSucesso` ✅ |
| DEL-02 | Excluir com ID inexistente | `ProdutoFactory.idInexistente()` | 200; `message = "Nenhum registro excluído"` | `ProdutoDeleteTest.deveRetornarMensagemQuandoExcluirProdutoInexistente` ✅ |
| DEL-03 | Excluir sem token | ID qualquer, sem header `Authorization` | 401; `message` contém "Token de acesso" | `ProdutoDeleteTest.naoDeveExcluirProdutoSemAutenticacao` ✅ |
| DEL-04 | Excluir com usuário comum | ID qualquer, token de usuário não administrador | 403; `message = "Rota exclusiva para administradores"` | `ProdutoDeleteTest.naoDeveExcluirProdutoComUsuarioComum` ✅ |
 
---
