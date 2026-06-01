package com.caio.receivables_api.repository;

import com.caio.receivables_api.model.entity.Transaction;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface TransactionRepository extends JpaRepository<Transaction, UUID> {
    // Queries customizadas para extrato serão adicionadas na fase 3.1
}
