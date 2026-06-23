# Busca CEP API

API REST em Spring Boot para consulta de CEP via ViaCEP, com persistencia de logs em banco H2, documentacao Swagger/OpenAPI e testes unitarios.

## Funcionalidades

- Consulta de CEP com integracao externa (ViaCEP)
- Normalizacao e validacao de CEP (com ou sem mascara)
- Registro de logs de consulta no banco de dados H2
- Endpoint de health check
- Documentacao interativa com Swagger UI
- Testes unitarios e de integracao (incluindo WireMock)

## Tecnologias

- Java 17
- Spring Boot 4.1.0
- Spring Web
- Spring Data JPA
- H2 Database
- Lombok
- SpringDoc OpenAPI
- JUnit 5 + Mockito + WireMock

## Como executar

### Pre-requisitos

- Java 17+
- Maven 3.9+

### Rodando localmente

```bash
mvn clean install
mvn spring-boot:run
```

A aplicacao sobe em:

- http://localhost:8080

## Endpoints principais

- `GET /api/v1/cep/buscar/{cep}`: consulta endereco pelo CEP
- `GET /api/v1/cep/health`: verifica status da aplicacao

### Exemplo

```bash
curl http://localhost:8080/api/v1/cep/buscar/01310-100
```

Resposta de sucesso (exemplo):

```json
{
  "cep": "01310-100",
  "logradouro": "Avenida Paulista",
  "bairro": "Bela Vista",
  "localidade": "Sao Paulo",
  "uf": "SP",
  "sucesso": true,
  "mensagemErro": null
}
```

## Swagger / OpenAPI

Com a aplicacao rodando:

- Swagger UI: http://localhost:8080/swagger-ui.html
- OpenAPI JSON: http://localhost:8080/api-docs

## Banco de dados H2

Com a aplicacao rodando:

- Console: http://localhost:8080/h2-console

Credenciais padrao:

- JDBC URL: `jdbc:h2:mem:cepdb`
- User: `sa`
- Password: (em branco)

## Executando testes

```bash
mvn clean test --no-transfer-progress
```

## Estrutura resumida

```text
src/main/java/com/example/buscaCep
  controller/
  service/
  client/
  repository/
  domain/
  config/
```

## Observacoes

- A URL da API externa e configuravel via propriedade `cep.api.url`.
- Os logs de consulta sao gravados na tabela `cep_logs`.
