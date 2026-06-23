package com.example.buscaCep;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.context.ActiveProfiles;

/**
 * Teste de contexto da aplicação.
 * Verifica se o Spring Boot consegue inicializar a aplicação com sucesso.
 */
@SpringBootTest
@ActiveProfiles("test")
@DisplayName("BuscaCepApplication - Teste de Contexto")
class BuscaCepApplicationTests {

	@Test
	@DisplayName("Deve carregar o contexto da aplicação com sucesso")
	void contextLoads() {
		// Teste passivo - apenas valida o carregamento do contexto
	}
}
