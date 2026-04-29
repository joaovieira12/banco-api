package com.bankapi.repository;

import com.bankapi.model.Conta;
import com.bankapi.model.Transacao;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

/**
 * Repositório de Transacao.
 *
 * Demonstra consultas mais avançadas:
 * - Paginação com Pageable
 * - Consultas personalizadas com @Query (JPQL)
 */
@Repository
public interface TransacaoRepository extends JpaRepository<Transacao, Long> {

    /**
     * Busca todas as transações de uma conta (enviadas ou recebidas).
     *
     * @Query usa JPQL (Java Persistence Query Language) - similar ao SQL
     * mas usa nomes das classes Java, não das tabelas SQL.
     *
     * Pageable permite paginar os resultados (ex: página 1, 10 itens por página)
     */
    @Query("SELECT t FROM Transacao t WHERE t.contaOrigem = :conta OR t.contaDestino = :conta " +
           "ORDER BY t.realizadaEm DESC")
    Page<Transacao> findByConta(@Param("conta") Conta conta, Pageable pageable);

    /**
     * Versão sem paginação - retorna as 10 transações mais recentes
     */
    @Query("SELECT t FROM Transacao t WHERE t.contaOrigem = :conta OR t.contaDestino = :conta " +
           "ORDER BY t.realizadaEm DESC LIMIT 10")
    List<Transacao> findTop10ByConta(@Param("conta") Conta conta);
}
