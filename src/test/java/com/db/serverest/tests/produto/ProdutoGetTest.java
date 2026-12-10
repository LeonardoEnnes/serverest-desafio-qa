package com.db.serverest.tests.produto;

import com.db.serverest.config.BaseTest;
import com.db.serverest.factory.ProdutoFactory;
import com.db.serverest.models.request.ProdutoRequest;
import org.testng.annotations.Test;
import java.util.Map;
import static io.restassured.module.jsv.JsonSchemaValidator.matchesJsonSchemaInClasspath;
import static org.hamcrest.Matchers.equalTo;
import static org.hamcrest.Matchers.greaterThan;
import static org.hamcrest.Matchers.hasItem;
import static org.hamcrest.Matchers.notNullValue;

public class ProdutoGetTest extends BaseTest {

    @Test(description = "Listar todos os produtos respeitando o contrato da lista")
    public void deveListarProdutosComSucesso() {
        ProdutoRequest produto = ProdutoFactory.produtoValido();
        String id = adminProdutos().criar(produto)
                .then()
                .statusCode(201)
                .extract()
                .path("_id");
        produtosCriados.add(id);

        publicProdutos().listar()
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/produto-lista.json"))
                .body("quantidade", greaterThan(0))
                .body("produtos._id", hasItem(id))
                .body("produtos.nome", hasItem(produto.getNome()));
    }

    @Test(description = "Filtrar produtos por nome via query param")
    public void deveFiltrarProdutoPorNome() {
        ProdutoRequest produto = ProdutoFactory.produtoValido();
        String id = adminProdutos().criar(produto)
                .then()
                .statusCode(201)
                .extract()
                .path("_id");
        produtosCriados.add(id);

        publicProdutos().listarComFiltro(Map.of("nome", produto.getNome()))
                .then()
                .statusCode(200)
                .body("quantidade", equalTo(1))
                .body("produtos[0]._id", equalTo(id))
                .body("produtos[0].preco", equalTo(produto.getPreco()));
    }

    @Test(description = "Buscar produto por ID existente respeitando o contrato do produto")
    public void deveBuscarProdutoPorIdComSucesso() {
        ProdutoRequest produto = ProdutoFactory.produtoValido();
        String id = adminProdutos().criar(produto)
                .then()
                .statusCode(201)
                .extract()
                .path("_id");
        produtosCriados.add(id);

        publicProdutos().buscarPorId(id)
                .then()
                .statusCode(200)
                .body(matchesJsonSchemaInClasspath("schemas/produto.json"))
                .body("_id", equalTo(id))
                .body("nome", equalTo(produto.getNome()))
                .body("preco", equalTo(produto.getPreco()))
                .body("descricao", equalTo(produto.getDescricao()))
                .body("quantidade", equalTo(produto.getQuantidade()));
    }

    @Test(description = "Buscar produto por ID inexistente")
    public void naoDeveEncontrarProdutoInexistente() {
        publicProdutos().buscarPorId(ProdutoFactory.idInexistente())
                .then()
                .statusCode(400)
                .body("message", notNullValue());
    }
}