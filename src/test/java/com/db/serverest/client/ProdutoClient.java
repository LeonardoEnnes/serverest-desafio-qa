package com.db.serverest.client;

import com.db.serverest.models.request.ProdutoRequest;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import java.util.Map;

import static io.restassured.RestAssured.given;

public class ProdutoClient {

    private static final String ENDPOINT = "/produtos";
    private final RequestSpecification spec;

    public ProdutoClient(RequestSpecification spec) {
        this.spec = spec;
    }

    public Response listar() {
        return given()
                .spec(spec)
                .when()
                .get(ENDPOINT);
    }

    public Response listarComFiltro(Map<String, ?> queryParams) {
        return given()
                .spec(spec)
                .queryParams(queryParams)
                .when()
                .get(ENDPOINT);
    }

    public Response buscarPorId(String id) {
        return given()
                .spec(spec)
                .pathParam("_id", id)
                .when()
                .get(ENDPOINT + "/{_id}");
    }

    public Response criar(ProdutoRequest produto) {
        return given()
                .spec(spec)
                .body(produto)
                .when()
                .post(ENDPOINT);
    }

    public Response atualizar(String id, ProdutoRequest produto) {
        return given()
                .spec(spec)
                .pathParam("_id", id)
                .body(produto)
                .when()
                .put(ENDPOINT + "/{_id}");
    }

    public Response excluir(String id) {
        return given()
                .spec(spec)
                .pathParam("_id", id)
                .when()
                .delete(ENDPOINT + "/{_id}");
    }
}