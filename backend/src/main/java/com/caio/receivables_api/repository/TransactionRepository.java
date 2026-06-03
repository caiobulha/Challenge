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

    // JOIN FETCH evita o problema N+1: carrega o Receivable junto com a Transaction em uma única query.
    // CAST(:param AS Type) resolve a inferência de tipo do PostgreSQL para parâmetros nullable.
    @Query(
        value = """
                SELECT t FROM Transaction t
                JOIN FETCH t.receivable r
                WHERE (CAST(:startDate AS LocalDateTime) IS NULL OR t.createdAt >= :startDate)
                AND (CAST(:endDate AS LocalDateTime) IS NULL OR t.createdAt <= :endDate)
                AND (CAST(:assignor AS String) IS NULL OR LOWER(r.assignor) LIKE LOWER(CONCAT('%', CAST(:assignor AS String), '%')))
                AND (CAST(:currency AS String) IS NULL OR r.currency = :currency)
                """,
        // countQuery obrigatória: Spring não consegue fazer COUNT numa query com JOIN FETCH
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

