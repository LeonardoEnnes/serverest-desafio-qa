package com.db.serverest.tests.produto;

import com.db.serverest.config.BaseTest;
import com.db.serverest.factory.ProdutoFactory;
import org.testng.annotations.Test;

import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;

public class ProdutoDeleteTest extends BaseTest {

    @Test(description = "Excluir produto existente com sucesso")
    public void deveExcluirProdutoComSucesso() {
        String id = adminProdutos().criar(ProdutoFactory.produtoValido())
                .then()
                .statusCode(201)
                .extract()
                .path("_id");

        adminProdutos().excluir(id)
                .then()
                .statusCode(200)
                .body("message", is("Registro excluído com sucesso"));

        adminProdutos().buscarPorId(id)
                .then()
                .statusCode(400);
    }

    @Test(description = "Excluir produto com ID inexistente não deve remover nada")
    public void deveRetornarMensagemQuandoExcluirProdutoInexistente() {
        adminProdutos().excluir(ProdutoFactory.idInexistente())
                .then()
                .statusCode(200)
                .body("message", is("Nenhum registro excluído"));
    }

    @Test(description = "Não deve excluir produto sem autenticação")
    public void naoDeveExcluirProdutoSemAutenticacao() {
        publicProdutos().excluir("qualquerId")
                .then()
                .statusCode(401)
                .body("message", containsString("Token de acesso"));
    }

    @Test(description = "Não deve excluir produto com usuário comum")
    public void naoDeveExcluirProdutoComUsuarioComum() {
        new com.db.serverest.client.ProdutoClient(userSpec).excluir("qualquerId")
                .then()
                .statusCode(403)
                .body("message", equalTo("Rota exclusiva para administradores"));
    }
}