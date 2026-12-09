package com.db.serverest.tests.produto;

import com.db.serverest.base.BaseTest;
import com.db.serverest.client.ProdutoClient;
import com.db.serverest.factory.ProdutoFactory;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

public class ProdutoDeleteTest extends BaseTest {

    private ProdutoClient adminClient() {
        return new ProdutoClient(authSpec);
    }

    @Test(description = "Excluir produto existente com sucesso")
    public void deveExcluirProdutoComSucesso() {
        String id = adminClient().criar(ProdutoFactory.produtoValido())
                .then()
                .statusCode(201)
                .extract()
                .path("_id");

        adminClient().excluir(id)
                .then()
                .statusCode(200)
                .body("message", is("Registro excluído com sucesso"));

        adminClient().buscarPorId(id)
                .then()
                .statusCode(400);
    }

    @Test(description = "Excluir produto com ID inexistente")
    public void deveRetornarMensagemQuandoExcluirProdutoInexistente() {
        adminClient().excluir("idInexistente123")
                .then()
                .statusCode(200)
                .body("message", is("Nenhum registro excluído"));
    }

    @Test(description = "Não deve excluir produto sem autenticação")
    public void naoDeveExcluirProdutoSemAutenticacao() {
        new ProdutoClient(publicSpec).excluir("qualquerId")
                .then()
                .statusCode(401)
                .body("message", containsString("Token de acesso"));
    }

    @Test(description = "Não deve excluir produto com usuário comum")
    public void naoDeveExcluirProdutoComUsuarioComum() {
        new ProdutoClient(userSpec).excluir("qualquerId")
                .then()
                .statusCode(403)
                .body("message", equalTo("Rota exclusiva para administradores"));
    }
}