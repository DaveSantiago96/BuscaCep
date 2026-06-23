package com.example.buscaCep.controller;

import com.example.buscaCep.domain.CepResponse;
import com.example.buscaCep.service.CepService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes HTTP do controller de CEP com MockMvc standalone.
 */
@DisplayName("CepController - Testes HTTP")
public class CepControllerTest {

    private MockMvc mockMvc;
    private CepService cepService;

    @BeforeEach
    void setUp() {
        cepService = mock(CepService.class);
        CepController cepController = new CepController(cepService);
        mockMvc = MockMvcBuilders.standaloneSetup(cepController).build();
    }

    @Test
    @DisplayName("Deve retornar 200 no health check")
    void testHealthCheck() throws Exception {
        mockMvc.perform(get("/api/v1/cep/health")
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(content().string("Aplicação está funcionando"));
    }

    @Test
    @DisplayName("Deve retornar 200 e dados do CEP quando busca com sucesso")
    void testBuscarCepComSucesso() throws Exception {
        String cep = "01310-100";
        CepResponse response = CepResponse.builder()
                .cep("01310-100")
                .logradouro("Avenida Paulista")
                .bairro("Bela Vista")
                .localidade("São Paulo")
                .uf("SP")
                .sucesso(true)
                .build();

        when(cepService.buscarCep(cep)).thenReturn(response);

        mockMvc.perform(get("/api/v1/cep/buscar/{cep}", cep)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sucesso").value(true));
    }

    @Test
    @DisplayName("Deve retornar 404 quando CEP não é encontrado")
    void testBuscarCepNaoEncontrado() throws Exception {
        String cep = "99999999";
        CepResponse response = CepResponse.builder()
                .cep("99999999")
                .sucesso(false)
                .mensagemErro("CEP não encontrado")
                .build();

        when(cepService.buscarCep(cep)).thenReturn(response);

        mockMvc.perform(get("/api/v1/cep/buscar/{cep}", cep)
                .contentType(MediaType.APPLICATION_JSON))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.sucesso").value(false));
    }
}
