package com.caio.receivables_api.repository;

import com.caio.receivables_api.model.entity.Transaction;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {

    //Query com JOIN para evitar o problema de N+1
    //Sem o JOIN, para cada registro na transactions, teriamos que fazer uma query a mais em receivables

    //Sem FETCH x Com FETCH

    //Sem FETCH
    //JPA busca a Transaction → objeto Transaction chega sem os dados do Receivable
    //Quando você acessa t.getReceivable().getAssignor() → JPA vai ao banco buscar o Receivable agora

    //Com FETCH
    //JPA busca a Transaction → objeto Transaction já chega com os dados do Receivable dentro
    //Quando você acessa t.getReceivable().getAssignor() → já está em memória, sem nova query
    @Query(
        value = """
                SELECT t FROM Transaction t
                JOIN FETCH t.receivable r
                WHERE (CAST(:startDate AS LocalDateTime) IS NULL OR t.createdAt >= :startDate)
                AND (CAST(:endDate AS LocalDateTime) IS NULL OR t.createdAt <= :endDate)
                AND (CAST(:assignor AS String) IS NULL OR LOWER(r.assignor) LIKE LOWER(CONCAT('%', CAST(:assignor AS String), '%')))
                AND (CAST(:currency AS String) IS NULL OR r.currency = :currency)
                """,
        //Essa query e obrigatoria, sem ela o Spring tenta fazer um COUNT em uma query com JOIN FETCH, que resulta em erro
        //Esse count e necessario para sabermos o totalPages da paginacao
        countQuery = """
                SELECT COUNT(t) FROM Transaction t
                JOIN t.receivable r
                WHERE (CAST(:startDate AS LocalDateTime) IS NULL OR t.createdAt >= :startDate)
                AND (CAST(:endDate AS LocalDateTime) IS NULL OR t.createdAt <= :endDate)
                AND (CAST(:assignor AS String) IS NULL OR LOWER(r.assignor) LIKE LOWER(CONCAT('%', CAST(:assignor AS String), '%')))
                AND (CAST(:currency AS String) IS NULL OR r.currency = :currency)
                """
    )
    Page<Transaction> findAllWithFilters(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("assignor") String assignor,
            @Param("currency") String currency,
            Pageable pageable
    );
}

