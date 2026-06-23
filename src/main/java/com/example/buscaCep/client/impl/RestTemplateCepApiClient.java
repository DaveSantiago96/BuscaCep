package com.example.buscaCep.client.impl;

import com.example.buscaCep.domain.CepApiResponse;
import com.example.buscaCep.service.CepApiClient;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;

/**
 * Implementação do cliente HTTP para consumir API de CEP.

 */
@Component
@RequiredArgsConstructor
@Slf4j
public class RestTemplateCepApiClient implements CepApiClient {

    private final RestTemplate restTemplate;

    @Value("${cep.api.url:https://viacep.com.br/ws}")
    private String apiUrl;

    @Override
    public CepApiResponse buscarCep(String cep) throws Exception {
        String cepLimpo = cep.replaceAll("[^0-9]", "");

        if (cepLimpo.length() != 8) {
            throw new IllegalArgumentException("CEP deve conter 8 dígitos");
        }

        try {
            String url = String.format("%s/%s/json", apiUrl, cepLimpo);
            log.info("Chamando API externa: {}", url);

            CepApiResponse response = restTemplate.getForObject(url, CepApiResponse.class);

            if (response != null && Boolean.TRUE.equals(response.getErro())) {
                throw new Exception("CEP não encontrado na API");
            }

            log.info("Resposta recebida da API para CEP: {}", cepLimpo);
            return response;
        } catch (RestClientException e) {
            log.error("Erro ao chamar API de CEP para {}: {}", cepLimpo, e.getMessage());
            throw new Exception("Erro ao consultar API de CEP", e);
        }
    }
}
