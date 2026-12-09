package com.db.serverest.tests.produto;

import com.db.serverest.base.BaseTest;
import com.db.serverest.client.ProdutoClient;
import com.db.serverest.factory.ProdutoFactory;
import com.db.serverest.models.request.ProdutoRequest;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.DataProvider;
import org.testng.annotations.Test;
import java.util.ArrayList;
import java.util.List;
import static org.hamcrest.Matchers.containsString;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.is;
import static org.hamcrest.Matchers.notNullValue;

public class ProdutoPostTest extends BaseTest {

    private final List<String> produtosCriados = new ArrayList<>();

    private ProdutoClient adminClient() {
        return new ProdutoClient(authSpec);
    }

    @AfterMethod(alwaysRun = true)
    public void limparProdutosCriados() {
        produtosCriados.forEach(id -> adminClient().excluir(id));
        produtosCriados.clear();
    }

    @Test(description = "Cadastro de produto com dados válidos")
    public void deveCadastrarProdutoComSucesso() {
        ProdutoRequest produto = ProdutoFactory.produtoValido();

        String id = adminClient().criar(produto)
                .then()
                .statusCode(201)
                .body("_id", notNullValue())
                .body("message", is("Cadastro realizado com sucesso"))
                .extract()
                .path("_id");

        produtosCriados.add(id);
    }

    @Test(description = "Não deve permitir cadastro com nome duplicado")
    public void naoDeveCadastrarProdutoComNomeDuplicado() {
        ProdutoRequest produto = ProdutoFactory.produtoValido();

        String id = adminClient().criar(produto)
                .then()
                .statusCode(201)
                .extract()
                .path("_id");
        produtosCriados.add(id);

        adminClient().criar(produto)
                .then()
                .statusCode(400)
                .body("message", equalTo("Já existe produto com esse nome"));
    }

    @DataProvider(name = "produtosInvalidos")
    public Object[][] produtosInvalidos() {
        ProdutoRequest base = ProdutoFactory.produtoValido();
        return new Object[][]{
                {base.toBuilder().nome(null).build(), "nome"},
                {base.toBuilder().nome("").build(), "nome"},
                {base.toBuilder().preco(0).build(), "preco"},
                {base.toBuilder().preco(-10).build(), "preco"},
                {base.toBuilder().descricao("").build(), "descricao"},
                {base.toBuilder().quantidade(-1).build(), "quantidade"}
        };
    }

    @Test(dataProvider = "produtosInvalidos", description = "PROD-03 - Validação de campos obrigatórios e limites")
    public void naoDeveCadastrarProdutoComDadosInvalidos(ProdutoRequest payloadInvalido, String campoComErro) {
        adminClient().criar(payloadInvalido)
                .then()
                .statusCode(400)
                .body(campoComErro, notNullValue());
    }

    @Test(description = "Não deve cadastrar produto sem token de autenticação")
    public void naoDeveCadastrarProdutoSemAutenticacao() {
        new ProdutoClient(publicSpec).criar(ProdutoFactory.produtoValido())
                .then()
                .statusCode(401)
                .body("message", containsString("Token de acesso"));
    }

    @Test(description = "Não deve cadastrar produto com usuário não administrador")
    public void naoDeveCadastrarProdutoComUsuarioComum() {
        new ProdutoClient(userSpec).criar(ProdutoFactory.produtoValido())
                .then()
                .statusCode(403)
                .body("message", equalTo("Rota exclusiva para administradores"));
    }
}