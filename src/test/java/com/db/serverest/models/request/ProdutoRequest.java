package com.db.serverest.models.request;

import com.fasterxml.jackson.annotation.JsonInclude;

@JsonInclude(JsonInclude.Include.NON_NULL)
public record ProdutoRequest(
        String nome,
        Integer preco,
        String descricao,
        Integer quantidade) {
}