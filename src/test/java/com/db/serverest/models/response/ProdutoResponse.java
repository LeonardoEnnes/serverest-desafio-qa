package com.db.serverest.models.response;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@NoArgsConstructor
@AllArgsConstructor
@JsonIgnoreProperties(ignoreUnknown = true)
public class ProdutoResponse {
    @JsonProperty("_id")
    private String id;
    private String nome;
    private Integer preco;
    private String descricao;
    private Integer quantidade;
}