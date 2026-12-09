package com.db.serverest.factory;

import com.db.serverest.models.request.UsuarioRequest;

import java.util.UUID;

public final class UsuarioFactory {

    private UsuarioFactory() {
    }

    public static UsuarioRequest adminValido() {
        return UsuarioRequest.builder()
                .nome("Admin QA")
                .email("admin_" + UUID.randomUUID() + "@qa.com")
                .password("teste123")
                .administrador("true")
                .build();
    }

    public static UsuarioRequest usuarioComumValido() {
        return UsuarioRequest.builder()
                .nome("User Comum QA")
                .email("user_" + UUID.randomUUID() + "@qa.com")
                .password("teste123")
                .administrador("false")
                .build();
    }
}