package com.example.buscaCep.domain;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO que representa a resposta da API da aplicação.
 * dados da resposta.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class CepResponse {

    private String cep;
    private String logradouro;
    private String bairro;
    private String localidade;
    private String uf;
    private Boolean sucesso;
    private String mensagemErro;
}
