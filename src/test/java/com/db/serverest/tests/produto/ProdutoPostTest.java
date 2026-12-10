package com.db.serverest.tests.produto;

import com.db.serverest.config.BaseTest;
import com.db.serverest.factory.ProdutoFactory;
import com.db.serverest.models.request.ProdutoRequest;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import io.restassured.response.Response;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

public class ProdutoPostTest extends BaseTest {

    @Test(description = "Cadastro de produto com dados válidos")
    public void deveCadastrarProdutoComSucesso() {
        ProdutoRequest produto = ProdutoFactory.produtoValido();

        String id = adminProdutos().criar(produto)
                .then()
                .statusCode(201)
                .body("_id", notNullValue())
                .body("message", is("Cadastro realizado com sucesso"))
                .extract()
                .path("_id");

        produtosCriados.add(id);
    }

    @Test(description = "Não deve cadastrar produto com nome duplicado")
    public void naoDeveCadastrarProdutoComNomeDuplicado() {
        ProdutoRequest produto = ProdutoFactory.produtoValido();

        String id = adminProdutos().criar(produto)
                .then()
                .statusCode(201)
                .extract()
                .path("_id");
        produtosCriados.add(id);

        adminProdutos().criar(produto)
                .then()
                .statusCode(400)
                .body("message", equalTo("Já existe produto com esse nome"));
    }

    @DataProvider(name = "produtosInvalidos")
    public Object[][] produtosInvalidos() {
        ProdutoRequest base = ProdutoFactory.produtoValido();
        return new Object[][]{
                {base.toBuilder().nome(null).build(), "nome", "nome é obrigatório"},
                {base.toBuilder().nome("   ").build(), "nome", "nome não pode ficar em branco"},
                {base.toBuilder().preco(null).build(), "preco", "preco é obrigatório"},
                {base.toBuilder().descricao(null).build(), "descricao", "descricao é obrigatório"},
                {base.toBuilder().quantidade(null).build(), "quantidade", "quantidade é obrigatório"},
                {base.toBuilder().quantidade(-10).build(), "quantidade", "quantidade deve ser maior ou igual a 0"}
        };
    }

    @Test(dataProvider = "produtosInvalidos",
            description = "PROD-03 - Não deve cadastrar produto com campo inválido ou ausente")
    public void naoDeveCadastrarProdutoComDadosInvalidos(ProdutoRequest payload, String campo, String mensagem) {
        Response response = adminProdutos().criar(payload);
        if (response.statusCode() == 201) {
            produtosCriados.add(response.path("_id"));
        }
        response.then()
                .statusCode(400)
                .body(campo, equalTo(mensagem));
    }

    @Test(description = "Não deve cadastrar produto sem token de autenticação")
    public void naoDeveCadastrarProdutoSemAutenticacao() {
        publicProdutos().criar(ProdutoFactory.produtoValido())
                .then()
                .statusCode(401)
                .body("message", containsString("Token de acesso"));
    }

    @Test(description = "Não deve cadastrar produto com usuário não administrador")
    public void naoDeveCadastrarProdutoComUsuarioComum() {
        new com.db.serverest.client.ProdutoClient(userSpec).criar(ProdutoFactory.produtoValido())
                .then()
                .statusCode(403)
                .body("message", equalTo("Rota exclusiva para administradores"));
    }

    @Test(enabled = false,
            description = "BUG - API aceita descrição com um único espaço (retorna 201, deveria retornar 400)")
    public void deveRejeitarDescricaoComEspacoUnico() {
        ProdutoRequest produto = ProdutoFactory.produtoValido().toBuilder().descricao(" ").build();

        Response response = adminProdutos().criar(produto);
        if (response.statusCode() == 201) {
            produtosCriados.add(response.path("_id"));
        }

        response.then()
                .statusCode(400)
                .body("descricao", equalTo("descricao não pode ficar em branco"));
    }
}