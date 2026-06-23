package com.example.buscaCep.repository;

import com.example.buscaCep.domain.CepLog;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

import static org.assertj.core.api.Assertions.assertThat;

/**
 * Testes de integração com banco de dados para o repositório de CepLog.
 */
@SpringBootTest
@ActiveProfiles("test")
@Transactional
@DisplayName("CepLogRepository - Testes de Integração")
public class CepLogRepositoryTest {

    @Autowired
    private CepLogRepository cepLogRepository;

    private CepLog cepLog1;
    private CepLog cepLog2;

    @BeforeEach
    void setUp() {
        cepLogRepository.deleteAll();

        cepLog1 = CepLog.builder()
                .cep("01310-100")
                .logradouro("Avenida Paulista")
                .bairro("Bela Vista")
                .localidade("São Paulo")
                .uf("SP")
                .dataConsulta(LocalDateTime.now())
                .sucesso(true)
                .resposta("{\"cep\":\"01310-100\"}")
                .build();

        cepLog2 = CepLog.builder()
                .cep("20040020")
                .logradouro("Avenida Rio Branco")
                .bairro("Centro")
                .localidade("Rio de Janeiro")
                .uf("RJ")
                .dataConsulta(LocalDateTime.now().minusHours(1))
                .sucesso(true)
                .resposta("{\"cep\":\"20040020\"}")
                .build();
    }

    @Test
    @DisplayName("Deve salvar um CepLog no banco de dados")
    void testSalvarCepLog() {
        CepLog salvo = cepLogRepository.save(cepLog1);
        assertThat(salvo).isNotNull();
        assertThat(salvo.getId()).isNotNull();
        assertThat(salvo.getCep()).isEqualTo("01310-100");
    }

    @Test
    @DisplayName("Deve buscar CepLog por número de CEP")
    void testBuscarPorCep() {
        cepLogRepository.save(cepLog1);
        cepLogRepository.save(cepLog2);

        List<CepLog> resultado = cepLogRepository.findByCep("01310-100");

        assertThat(resultado).isNotEmpty();
        assertThat(resultado).hasSize(1);
    }

    @Test
    @DisplayName("Deve contar consultas bem-sucedidas")
    void testContarConsultasBemsucedidas() {
        cepLogRepository.save(cepLog1);
        cepLogRepository.save(cepLog2);

        long total = cepLogRepository.countBySucessoTrue();

        assertThat(total).isEqualTo(2);
    }
}
