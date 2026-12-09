package com.db.serverest.client;

import com.db.serverest.models.request.LoginRequest;
import io.restassured.response.Response;
import io.restassured.specification.RequestSpecification;

import static io.restassured.RestAssured.given;

public class AuthClient {

    private static final String ENDPOINT = "/login";
    private final RequestSpecification spec;

    public AuthClient(RequestSpecification spec) {
        this.spec = spec;
    }

    public Response autenticar(LoginRequest login) {
        return given()
                .spec(spec)
                .body(login)
                .when()
                .post(ENDPOINT);
    }
}