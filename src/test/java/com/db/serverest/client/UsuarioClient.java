package com.db.serverest.client;

import com.db.serverest.models.request.UsuarioRequest;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public class UsuarioClient {

    private static final String ENDPOINT = "/usuarios";
    private final RequestSpecification spec;

    public UsuarioClient(RequestSpecification spec) {
        this.spec = spec;
    }

    public Response criar(UsuarioRequest usuario) {
        return given()
                .spec(spec)
                .body(usuario)
                .when()
                .post(ENDPOINT);
    }

    public Response excluir(String id) {
        return given()
                .spec(spec)
                .pathParam("_id", id)
                .when()
                .delete(ENDPOINT + "/{_id}");
    }
}