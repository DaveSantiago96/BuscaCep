package com.example.buscaCep.repository;

import com.example.buscaCep.domain.CepLog;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

/**
 * Repository para persistência de CepLog.

 */
@Repository
public interface CepLogRepository extends JpaRepository<CepLog, Long> {

    /**
     * Busca logs de CEP por número de CEP.
     *
     * @param cep Número do CEP
     * @return Lista de logs encontrados
     */
    List<CepLog> findByCep(String cep);

    /**
     * Busca logs de CEP em um período específico.
     *
     * @param dataInicio Data inicial
     * @param dataFim    Data final
     * @return Lista de logs encontrados
     */
    List<CepLog> findByDataConsultaBetween(LocalDateTime dataInicio, LocalDateTime dataFim);

    /**
     * Conta consultas bem-sucedidas.
     *
     * @return Quantidade de consultas bem-sucedidas
     */
    long countBySucessoTrue();
}
