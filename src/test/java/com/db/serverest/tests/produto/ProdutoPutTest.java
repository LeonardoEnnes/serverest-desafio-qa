package com.db.serverest.tests.produto;

import com.db.serverest.config.BaseTest;
import com.db.serverest.factory.ProdutoFactory;
import com.db.serverest.models.request.ProdutoRequest;
import org.testng.annotations.Test;
import java.util.UUID;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

public class ProdutoPutTest extends BaseTest {

    @Test(description = "Atualizar produto existente com sucesso")
    public void deveAtualizarProdutoComSucesso() {
        ProdutoRequest original = ProdutoFactory.produtoValido();
        String id = adminProdutos().criar(original)
                .then()
                .statusCode(201)
                .extract()
                .path("_id");
        produtosCriados.add(id);

        ProdutoRequest atualizado = original.toBuilder()
                .nome("Editado_" + UUID.randomUUID())
                .preco(250)
                .quantidade(20)
                .build();

        adminProdutos().atualizar(id, atualizado)
                .then()
                .statusCode(200)
                .body("message", is("Registro alterado com sucesso"));

        adminProdutos().buscarPorId(id)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/produto.json"))
                .body("nome", equalTo(atualizado.getNome()))
                .body("preco", equalTo(250))
                .body("quantidade", equalTo(20));
    }

    @Test(description = "Atualizar produto com ID inexistente deve criar novo registro")
    public void deveCriarProdutoQuandoPutComIdInexistente() {
        String idGerado = adminProdutos().atualizar(ProdutoFactory.idInexistente(), ProdutoFactory.produtoValido())
                .then()
                .statusCode(201)
                .body("message", is("Cadastro realizado com sucesso"))
                .body("_id", notNullValue())
                .extract()
                .path("_id");

        produtosCriados.add(idGerado);
    }

    @Test(description = "Não deve atualizar produto para um nome já existente")
    public void naoDeveAtualizarProdutoComNomeDuplicado() {
        ProdutoRequest produtoA = ProdutoFactory.produtoValido();
        ProdutoRequest produtoB = ProdutoFactory.produtoValido();

        String idA = adminProdutos().criar(produtoA).then().statusCode(201).extract().path("_id");
        String idB = adminProdutos().criar(produtoB).then().statusCode(201).extract().path("_id");
        produtosCriados.add(idA);
        produtosCriados.add(idB);

        ProdutoRequest conflito = produtoB.toBuilder()
                .nome(produtoA.getNome())
                .build();

        adminProdutos().atualizar(idB, conflito)
                .then()
                .statusCode(400)
                .body("message", equalTo("Já existe produto com esse nome"));
    }

    @Test(description = "Não deve atualizar produto sem autenticação")
    public void naoDeveAtualizarProdutoSemAutenticacao() {
        publicProdutos().atualizar("qualquerId", ProdutoFactory.produtoValido())
                .then()
                .statusCode(401)
                .body("message", containsString("Token de acesso"));
    }

    @Test(description = "Não deve atualizar produto com usuário comum")
    public void naoDeveAtualizarProdutoComUsuarioComum() {
        new com.db.serverest.client.ProdutoClient(userSpec).atualizar("qualquerId", ProdutoFactory.produtoValido())
                .then()
                .statusCode(403)
                .body("message", equalTo("Rota exclusiva para administradores"));
    }
}