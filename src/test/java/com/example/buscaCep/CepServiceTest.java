package com.example.buscaCep.service;

import com.example.buscaCep.domain.CepApiResponse;
import com.example.buscaCep.domain.CepLog;
import com.example.buscaCep.domain.CepResponse;
import com.example.buscaCep.repository.CepLogRepository;
import com.example.buscaCep.service.CepApiClient;
import com.example.buscaCep.service.impl.CepServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.assertj.core.api.Assertions.assertThat;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;

/**
 * Testes unitários para o serviço de CEP.
 * Segue o princípio de Single Responsibility: responsável apenas por testes do
 * CepService.
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("CepService - Testes Unitários")
public class CepServiceTest {

    private CepService cepService;

    @Mock
    private CepApiClient cepApiClient;

    @Mock
    private CepLogRepository cepLogRepository;

    private ObjectMapper objectMapper;

    @BeforeEach
    void setUp() {
        objectMapper = new ObjectMapper();
        cepService = new CepServiceImpl(cepApiClient, cepLogRepository, objectMapper);
    }

    @Test
    @DisplayName("Deve buscar CEP com sucesso e registrar log")
    void testBuscarCepComSucesso() throws Exception {
        // Arrange
        String cep = "01310100";
        CepApiResponse apiResponse = CepApiResponse.builder()
                .cep("01310-100")
                .logradouro("Avenida Paulista")
                .bairro("Bela Vista")
                .localidade("São Paulo")
                .uf("SP")
                .erro(false)
                .build();

        when(cepApiClient.buscarCep("01310100")).thenReturn(apiResponse);
        when(cepLogRepository.save(any(CepLog.class))).thenReturn(new CepLog());

        // Act
        CepResponse response = cepService.buscarCep(cep);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getSucesso()).isTrue();
        assertThat(response.getCep()).isEqualTo("01310-100");
        assertThat(response.getLogradouro()).isEqualTo("Avenida Paulista");
        assertThat(response.getBairro()).isEqualTo("Bela Vista");
        assertThat(response.getLocalidade()).isEqualTo("São Paulo");
        assertThat(response.getUf()).isEqualTo("SP");

        // Verifica que o log foi registrado
        verify(cepLogRepository, times(1)).save(any(CepLog.class));
    }

    @Test
    @DisplayName("Deve buscar CEP com máscara e remover caracteres especiais")
    void testBuscarCepComMascara() throws Exception {
        // Arrange
        String cepComMascara = "01310-100";
        CepApiResponse apiResponse = CepApiResponse.builder()
                .cep("01310-100")
                .logradouro("Avenida Paulista")
                .bairro("Bela Vista")
                .localidade("São Paulo")
                .uf("SP")
                .erro(false)
                .build();

        when(cepApiClient.buscarCep("01310100")).thenReturn(apiResponse);
        when(cepLogRepository.save(any(CepLog.class))).thenReturn(new CepLog());

        // Act
        CepResponse response = cepService.buscarCep(cepComMascara);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getSucesso()).isTrue();

        // Verifica que a API foi chamada com CEP sem máscara
        ArgumentCaptor<String> captor = ArgumentCaptor.forClass(String.class);
        verify(cepApiClient).buscarCep(captor.capture());
        assertThat(captor.getValue()).isEqualTo("01310100");
    }

    @Test
    @DisplayName("Deve tratar erro quando API retorna CEP não encontrado")
    void testBuscarCepNaoEncontrado() throws Exception {
        // Arrange
        String cep = "99999999";
        when(cepApiClient.buscarCep("99999999"))
                .thenThrow(new Exception("CEP não encontrado"));
        when(cepLogRepository.save(any(CepLog.class))).thenReturn(new CepLog());

        // Act
        CepResponse response = cepService.buscarCep(cep);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getSucesso()).isFalse();
        assertThat(response.getMensagemErro()).isNotEmpty();
        assertThat(response.getCep()).isEqualTo("99999999");

        // Verifica que o log de erro foi registrado
        verify(cepLogRepository, times(1)).save(any(CepLog.class));
    }

    @Test
    @DisplayName("Deve tratar erro de conexão com a API")
    void testBuscarCepComErroDeConexao() throws Exception {
        // Arrange
        String cep = "01310100";
        when(cepApiClient.buscarCep(anyString()))
                .thenThrow(new Exception("Falha ao conectar na API"));

        // Act
        CepResponse response = cepService.buscarCep(cep);

        // Assert
        assertThat(response).isNotNull();
        assertThat(response.getSucesso()).isFalse();
        assertThat(response.getMensagemErro()).contains("Falha ao conectar");
    }

    @Test
    @DisplayName("Deve validar CEP com 8 dígitos")
    void testBuscarCepInvalido() throws Exception {
        // Arrange
        String cepInvalido = "123";
        when(cepApiClient.buscarCep(anyString()))
                .thenThrow(new IllegalArgumentException("CEP deve conter 8 dígitos"));

        // Act
        CepResponse response = cepService.buscarCep(cepInvalido);

        // Assert
        assertThat(response.getSucesso()).isFalse();
    }
}
