package com.example.buscaCep.controller;

import com.example.buscaCep.domain.CepResponse;
import com.example.buscaCep.service.CepService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

/**
 * Controller REST para operações de busca de CEP.

 */
@RestController
@RequestMapping("/api/v1/cep")
@RequiredArgsConstructor
@Slf4j
public class CepController {

    private final CepService cepService;

    /**
     * Busca informações de um CEP.
     *
     * @param cep Número do CEP (com ou sem máscara)
     * @return Resposta com informações do CEP
     */
    @GetMapping("/buscar/{cep}")
    public ResponseEntity<CepResponse> buscarCep(@PathVariable String cep) {
        log.info("Recebida requisição para buscar CEP: {}", cep);

        CepResponse response = cepService.buscarCep(cep);

        if (Boolean.TRUE.equals(response.getSucesso())) {
            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(response);
        }
    }

    /**
     * Endpoint de health check.
     *
     * @return Status da aplicação
     */
    @GetMapping("/health")
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("Aplicação está funcionando");
    }
}
