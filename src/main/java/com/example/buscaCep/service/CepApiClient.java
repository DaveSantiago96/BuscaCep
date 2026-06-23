package com.example.buscaCep.service;

import com.example.buscaCep.domain.CepApiResponse;

/**
 * Interface para o cliente que busca CEP em uma API externa.

 */
public interface CepApiClient {

    /**
     * Busca informações de CEP em uma API externa.
     *
     * @param cep Número do CEP sem máscara
     * @return Resposta da API com informações do CEP
     * @throws Exception se houver erro na chamada da API
     */
    CepApiResponse buscarCep(String cep) throws Exception;
}
