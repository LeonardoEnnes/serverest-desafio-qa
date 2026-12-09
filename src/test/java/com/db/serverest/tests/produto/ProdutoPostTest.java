package com.db.serverest.tests.produto;

import com.db.serverest.base.BaseTest;
import com.db.serverest.client.ProdutoClient;
import com.db.serverest.models.request.ProdutoRequest;
import org.testng.annotations.Test;

import java.util.UUID;

import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

public class ProdutoPostTest extends BaseTest {

    private ProdutoClient produtoClient() {
        return new ProdutoClient(authSpec);
    }

    @Test(description = "Cadastro de produto com dados válidos")
    public void deveCadastrarProdutoComSucesso() {
        var produto = new ProdutoRequest("P_qa_" + UUID.randomUUID(), 99, "Teste", 5);

        produtoClient().criar(produto)
                .then()
                .log().ifValidationFails()
                .statusCode(201)
                .body("_id", notNullValue())
                .body("message", is("Cadastro realizado com sucesso"));
    }

    @Test(description = "Cadastro com nome já existente")
    public void naoDeveCadastrarProdutoComNomeDuplicado() {
        var produto = new ProdutoRequest("P_qa_" + UUID.randomUUID(), 99, "Teste", 5);

        produtoClient().criar(produto)
                .then().statusCode(201);

        produtoClient().criar(produto)
                .then()
                .log().ifValidationFails()
                .statusCode(400)
                .body("message", is("Já existe produto com esse nome"));
    }
}