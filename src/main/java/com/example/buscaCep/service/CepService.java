package com.example.buscaCep.service;

import com.example.buscaCep.domain.CepResponse;

/**
 * Interface para o serviço de busca de CEP.
 */
public interface CepService {

    /**
     * Busca informações de um CEP e registra a operação em log.
     *
     * @param cep Número do CEP (com ou sem máscara)
     * @return Resposta com informações do CEP ou erro
     */
    CepResponse buscarCep(String cep);
}
