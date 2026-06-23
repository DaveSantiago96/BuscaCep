package com.example.buscaCep.domain;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;

/**
 * Entidade que representa o log de uma consulta de CEP realizada.
 * representar os dados persistidos.
 */
@Entity
@Table(name = "cep_logs")
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class CepLog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false)
    private String cep;

    @Column(nullable = false)
    private String logradouro;

    @Column(nullable = false)
    private String bairro;

    @Column(nullable = false)
    private String localidade;

    @Column(nullable = false)
    private String uf;

    @Column(nullable = false)
    private LocalDateTime dataConsulta;

    @Column(columnDefinition = "TEXT")
    private String resposta;

    @Column(nullable = false)
    private Boolean sucesso;

    private String mensagemErro;
}
