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

    // SQL nativo para evitar o overhead do parser JPQL e aproveitar otimizações específicas do PostgreSQL.
    // CAST(:param AS TYPE) resolve a ambiguidade de tipo quando o parâmetro é NULL:
    // sem o CAST o driver JDBC não consegue inferir o tipo e o PostgreSQL lança "could not determine data type".
    @Query(
        value = """
                SELECT t.* FROM transactions t
                JOIN receivables r ON r.id = t.receivable_id
                WHERE (CAST(:startDate AS TIMESTAMP) IS NULL OR t.created_at >= CAST(:startDate AS TIMESTAMP))
                  AND (CAST(:endDate AS TIMESTAMP) IS NULL OR t.created_at <= CAST(:endDate AS TIMESTAMP))
                  AND (CAST(:assignor AS TEXT) IS NULL OR LOWER(r.assignor) LIKE LOWER(CONCAT('%', CAST(:assignor AS TEXT), '%')))
                  AND (CAST(:currency AS TEXT) IS NULL OR r.currency = CAST(:currency AS TEXT))
                ORDER BY t.created_at DESC
                """,
        countQuery = """
                SELECT COUNT(t.id) FROM transactions t
                JOIN receivables r ON r.id = t.receivable_id
                WHERE (CAST(:startDate AS TIMESTAMP) IS NULL OR t.created_at >= CAST(:startDate AS TIMESTAMP))
                  AND (CAST(:endDate AS TIMESTAMP) IS NULL OR t.created_at <= CAST(:endDate AS TIMESTAMP))
                  AND (CAST(:assignor AS TEXT) IS NULL OR LOWER(r.assignor) LIKE LOWER(CONCAT('%', CAST(:assignor AS TEXT), '%')))
                  AND (CAST(:currency AS TEXT) IS NULL OR r.currency = CAST(:currency AS TEXT))
                """,
        nativeQuery = true
    )
    Page<Transaction> findAllWithFilters(
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate,
            @Param("assignor") String assignor,
            @Param("currency") String currency,
            Pageable pageable
    );
}

