package com.example.buscaCep.service.impl;

import com.example.buscaCep.domain.CepApiResponse;
import com.example.buscaCep.domain.CepLog;
import com.example.buscaCep.domain.CepResponse;
import com.example.buscaCep.repository.CepLogRepository;
import com.example.buscaCep.service.CepApiClient;
import com.example.buscaCep.service.CepService;
import com.fasterxml.jackson.databind.ObjectMapper;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

/**
 * Implementação do serviço de busca de CEP.
 * Orquestra chamadas à API externa e registro de logs.
 */
@Service
@RequiredArgsConstructor
@Slf4j
public class CepServiceImpl implements CepService {

    private final CepApiClient cepApiClient;
    private final CepLogRepository cepLogRepository;
    private final ObjectMapper objectMapper;

    @Override
    public CepResponse buscarCep(String cep) {
        String cepLimpo = cep.replaceAll("[^0-9]", "");
        LocalDateTime dataBusca = LocalDateTime.now();

        try {
            CepApiResponse apiResponse = cepApiClient.buscarCep(cepLimpo);
            registrarLogSucesso(apiResponse, dataBusca);
            return construirResposta(apiResponse, true, null);
        } catch (Exception e) {
            log.error("Erro ao buscar CEP {}: {}", cepLimpo, e.getMessage(), e);
            registrarLogErro(cepLimpo, dataBusca, e.getMessage());
            return CepResponse.builder()
                    .cep(cepLimpo)
                    .sucesso(false)
                    .mensagemErro(e.getMessage())
                    .build();
        }
    }

    private void registrarLogSucesso(CepApiResponse apiResponse, LocalDateTime dataBusca) {
        try {
            CepLog cepLog = CepLog.builder()
                    .cep(apiResponse.getCep())
                    .logradouro(apiResponse.getLogradouro())
                    .bairro(apiResponse.getBairro())
                    .localidade(apiResponse.getLocalidade())
                    .uf(apiResponse.getUf())
                    .dataConsulta(dataBusca)
                    .resposta(objectMapper.writeValueAsString(apiResponse))
                    .sucesso(true)
                    .build();
            cepLogRepository.save(cepLog);
        } catch (Exception e) {
            log.error("Erro ao registrar log: {}", e.getMessage(), e);
        }
    }

    private void registrarLogErro(String cepErro, LocalDateTime dataBusca, String mensagemErro) {
        try {
            CepLog cepLogError = CepLog.builder()
                    .cep(cepErro)
                    .logradouro("")
                    .bairro("")
                    .localidade("")
                    .uf("")
                    .dataConsulta(dataBusca)
                    .sucesso(false)
                    .mensagemErro(mensagemErro)
                    .build();
            cepLogRepository.save(cepLogError);
        } catch (Exception e) {
            log.error("Erro ao registrar log de erro: {}", e.getMessage(), e);
        }
    }

    /**
     * Constrói resposta formatada a partir da resposta da API.
     */
    private CepResponse construirResposta(CepApiResponse apiResponse, Boolean sucesso, String erro) {
        return CepResponse.builder()
                .cep(apiResponse.getCep())
                .logradouro(apiResponse.getLogradouro())
                .bairro(apiResponse.getBairro())
                .localidade(apiResponse.getLocalidade())
                .uf(apiResponse.getUf())
                .sucesso(sucesso)
                .mensagemErro(erro)
                .build();
    }
}
