package com.example.buscaCep;

import com.example.buscaCep.domain.CepLog;
import com.example.buscaCep.domain.CepResponse;
import com.example.buscaCep.repository.CepLogRepository;
import com.example.buscaCep.service.CepService;
import com.github.tomakehurst.wiremock.WireMockServer;
import org.junit.jupiter.api.AfterAll;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.context.DynamicPropertyRegistry;
import org.springframework.test.context.DynamicPropertySource;

import java.util.List;

import static com.github.tomakehurst.wiremock.client.WireMock.aResponse;
import static com.github.tomakehurst.wiremock.client.WireMock.get;
import static com.github.tomakehurst.wiremock.client.WireMock.urlEqualTo;
import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
@ActiveProfiles("test")
@DisplayName("CepService - Integração com Wiremock")
class CepWiremockIntegrationTest {

    private static final int WIREMOCK_PORT = 8888;
    private static final WireMockServer WIREMOCK = new WireMockServer(WIREMOCK_PORT);

    @Autowired
    private CepService cepService;

    @Autowired
    private CepLogRepository cepLogRepository;

    @DynamicPropertySource
    static void wiremockProperties(DynamicPropertyRegistry registry) {
        registry.add("cep.api.url", () -> "http://localhost:" + WIREMOCK_PORT + "/ws");
    }

    @BeforeAll
    static void beforeAll() {
        WIREMOCK.start();
    }

    @AfterAll
    static void afterAll() {
        WIREMOCK.stop();
    }

    @BeforeEach
    void setup() {
        WIREMOCK.resetAll();
        cepLogRepository.deleteAll();
    }

    @Test
    @DisplayName("Deve consultar CEP via Wiremock e gravar log de sucesso")
    void deveBuscarCepComSucessoViaWiremock() {
        WIREMOCK.stubFor(get(urlEqualTo("/ws/01310100/json"))
                .willReturn(aResponse()
                        .withStatus(200)
                        .withHeader("Content-Type", "application/json")
                        .withBody("""
                                {
                                  "cep": "01310-100",
                                  "logradouro": "Avenida Paulista",
                                  "bairro": "Bela Vista",
                                  "localidade": "Sao Paulo",
                                  "uf": "SP"
                                }
                                """)));

        CepResponse response = cepService.buscarCep("01310-100");

        assertThat(response).isNotNull();
        assertThat(response.getSucesso()).isTrue();
        assertThat(response.getCep()).isEqualTo("01310-100");
        assertThat(response.getUf()).isEqualTo("SP");

        List<CepLog> logs = cepLogRepository.findByCep("01310-100");
        assertThat(logs).isNotEmpty();
        assertThat(logs.get(0).getSucesso()).isTrue();
        assertThat(logs.get(0).getMensagemErro()).isNull();
    }
}
