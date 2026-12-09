package com.db.serverest.base;

import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;
import java.util.Map;
import java.util.UUID;
import static io.restassured.RestAssured.given;
import static org.hamcrest.Matchers.notNullValue;

public abstract class BaseTest {

    protected static RequestSpecification publicSpec;
    protected static RequestSpecification authSpec;
    private static String adminId;

    @BeforeSuite
    public void setup() {
        RestAssured.baseURI = "https://serverest.dev";

        publicSpec = new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();

        String email = "admin_" + UUID.randomUUID() + "@qa.com";
        String senha = "teste";

        adminId = given().spec(publicSpec)
                .body(Map.of("nome", "Admin QA", "email", email,
                        "password", senha, "administrador", "true"))
                .when().post("/usuarios")
                .then().statusCode(201).body("_id", notNullValue())
                .extract().path("_id");

        String token = given().spec(publicSpec)
                .body(Map.of("email", email, "password", senha))
                .when().post("/login")
                .then().statusCode(200)
                .extract().path("authorization");

        authSpec = new RequestSpecBuilder()
                .addRequestSpecification(publicSpec)
                .addHeader("Authorization", token)
                .build();
    }

    @AfterSuite
    public void teardown() {
        if (adminId != null) {
            given().spec(publicSpec)
                    .pathParam("_id", adminId)
                    .when().delete("/usuarios/{_id}");
        }
    }
}