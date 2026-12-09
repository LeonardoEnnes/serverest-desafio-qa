package com.db.serverest.client;

import com.db.serverest.models.request.ProdutoRequest;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public class ProdutoClient {

    private final RequestSpecification spec;

    public ProdutoClient(RequestSpecification spec) {
        this.spec = spec;
    }

    public Response criar(ProdutoRequest produto) {
        return given().spec(spec)
                .body(produto)
                .when()
                .post("/produtos");
    }

    public Response buscarPorId(String id) {
        return given().spec(spec)
                .pathParam("_id", id)
                .when()
                .get("/produtos/{_id}");
    }

    public Response excluir(String id) {
        return given().spec(spec)
                .pathParam("_id", id)
                .when()
                .delete("/produtos/{_id}");
    }
}