package com.db.serverest.tests.produto;

import com.db.serverest.base.BaseTest;
import com.db.serverest.client.ProdutoClient;
import com.db.serverest.factory.ProdutoFactory;
import com.db.serverest.models.request.ProdutoRequest;
import com.db.serverest.models.response.ProdutoResponse;
import org.testng.Assert;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.Test;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

public class ProdutoGetTest extends BaseTest {

    private final List<String> produtosCriados = new ArrayList<>();

    private ProdutoClient adminClient() {
        return new ProdutoClient(authSpec);
    }

    private ProdutoClient publicClient() {
        return new ProdutoClient(publicSpec);
    }

    @AfterMethod(alwaysRun = true)
    public void limparProdutosCriados() {
        produtosCriados.forEach(id -> adminClient().excluir(id));
        produtosCriados.clear();
    }

    @Test(description = "Listar todos os produtos")
    public void deveListarProdutosComSucesso() {
        ProdutoRequest produto = ProdutoFactory.produtoValido();
        String id = adminClient().criar(produto)
                .then()
                .statusCode(201)
                .extract()
                .path("_id");
        produtosCriados.add(id);

        publicClient().listar()
                .then()
                .statusCode(200)
                .body("quantidade", greaterThan(0))
                .body("produtos._id", hasItem(id))
                .body("produtos.nome", hasItem(produto.getNome()));
    }

    @Test(description = "Filtrar produtos por nome via query param")
    public void deveFiltrarProdutoPorNome() {
        ProdutoRequest produto = ProdutoFactory.produtoValido();
        String id = adminClient().criar(produto)
                .then()
                .statusCode(201)
                .extract()
                .path("_id");
        produtosCriados.add(id);

        publicClient().listarComFiltro(Map.of("nome", produto.getNome()))
                .then()
                .statusCode(200)
                .body("quantidade", equalTo(1))
                .body("produtos[0]._id", equalTo(id))
                .body("produtos[0].preco", equalTo(produto.getPreco()));
    }

    @Test(description = "Buscar produto por ID existente e desserializar resposta")
    public void deveBuscarProdutoPorIdComSucesso() {
        ProdutoRequest produto = ProdutoFactory.produtoValido();
        String id = adminClient().criar(produto)
                .then()
                .statusCode(201)
                .extract()
                .path("_id");
        produtosCriados.add(id);

        ProdutoResponse response = publicClient().buscarPorId(id)
                .then()
                .statusCode(200)
                .extract()
                .as(ProdutoResponse.class);

        Assert.assertEquals(response.getId(), id);
        Assert.assertEquals(response.getNome(), produto.getNome());
        Assert.assertEquals(response.getPreco(), produto.getPreco());
        Assert.assertEquals(response.getDescricao(), produto.getDescricao());
        Assert.assertEquals(response.getQuantidade(), produto.getQuantidade());
    }

    @Test(description = "PROD-09 - Buscar produto por ID inexistente")
    public void naoDeveEncontrarProdutoInexistente() {
        publicClient().buscarPorId("idInexistente123")
                .then()
                .statusCode(400)
                .body("message", notNullValue());
    }
}