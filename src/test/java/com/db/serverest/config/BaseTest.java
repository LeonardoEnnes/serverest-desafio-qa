package com.db.serverest.config;

import com.db.serverest.client.AuthClient;
import com.db.serverest.client.ProdutoClient;
import com.db.serverest.client.UsuarioClient;
import com.db.serverest.factory.UsuarioFactory;
import com.db.serverest.models.request.LoginRequest;
import com.db.serverest.models.request.UsuarioRequest;
import io.restassured.RestAssured;
import io.restassured.builder.RequestSpecBuilder;
import io.restassured.http.ContentType;
import io.restassured.specification.RequestSpecification;
import org.testng.annotations.AfterMethod;
import org.testng.annotations.AfterSuite;
import org.testng.annotations.BeforeSuite;

import java.util.ArrayList;
import java.util.List;

import static org.hamcrest.Matchers.notNullValue;

public abstract class BaseTest {

    protected static RequestSpecification publicSpec;
    protected static RequestSpecification authSpec;
    protected static RequestSpecification userSpec;

    protected final List<String> produtosCriados = new ArrayList<>();

    private static String adminId;
    private static String userId;

    @BeforeSuite
    public void setup() {
        RestAssured.baseURI = System.getProperty("baseUrl", "https://serverest.dev");
        RestAssured.enableLoggingOfRequestAndResponseIfValidationFails();

        publicSpec = new RequestSpecBuilder()
                .setContentType(ContentType.JSON)
                .setAccept(ContentType.JSON)
                .build();

        UsuarioClient usuarioClient = new UsuarioClient(publicSpec);
        AuthClient authClient = new AuthClient(publicSpec);

        UsuarioRequest admin = UsuarioFactory.adminValido();
        adminId = criarUsuarioEExtrairId(usuarioClient, admin);
        authSpec = criarSpecAutenticada(authClient, admin);

        UsuarioRequest userComum = UsuarioFactory.usuarioComumValido();
        userId = criarUsuarioEExtrairId(usuarioClient, userComum);
        userSpec = criarSpecAutenticada(authClient, userComum);
    }

    @AfterMethod(alwaysRun = true)
    public void limparProdutosCriados() {
        produtosCriados.forEach(id -> adminProdutos().excluir(id));
        produtosCriados.clear();
    }

    @AfterSuite(alwaysRun = true)
    public void teardown() {
        UsuarioClient usuarioClient = new UsuarioClient(publicSpec);
        if (adminId != null) {
            usuarioClient.excluir(adminId);
        }
        if (userId != null) {
            usuarioClient.excluir(userId);
        }
    }

    protected ProdutoClient adminProdutos() {
        return new ProdutoClient(authSpec);
    }

    protected ProdutoClient publicProdutos() {
        return new ProdutoClient(publicSpec);
    }

    private String criarUsuarioEExtrairId(UsuarioClient client, UsuarioRequest usuario) {
        return client.criar(usuario)
                .then()
                .statusCode(201)
                .body("_id", notNullValue())
                .extract()
                .path("_id");
    }

    private RequestSpecification criarSpecAutenticada(AuthClient authClient, UsuarioRequest usuario) {
        LoginRequest login = LoginRequest.builder()
                .email(usuario.getEmail())
                .password(usuario.getPassword())
                .build();

        String token = authClient.autenticar(login)
                .then()
                .statusCode(200)
                .body("authorization", notNullValue())
                .extract()
                .path("authorization");

        return new RequestSpecBuilder()
                .addRequestSpecification(publicSpec)
                .addHeader("Authorization", token)
                .build();
    }
}