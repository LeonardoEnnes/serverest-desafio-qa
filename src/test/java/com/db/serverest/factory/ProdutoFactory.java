package com.db.serverest.factory;

import com.db.serverest.models.request.ProdutoRequest;

import java.util.UUID;

public final class ProdutoFactory {

    private ProdutoFactory() {
    }

    public static String idInexistente() {
        return UUID.randomUUID().toString().replace("-", "").substring(0, 16);
    }

    public static ProdutoRequest produtoValido() {
        return ProdutoRequest.builder()
                .nome("Produto_QA_" + UUID.randomUUID())
                .preco(99)
                .descricao("Produto gerado automaticamente para testes de API")
                .quantidade(10)
                .build();
    }
}