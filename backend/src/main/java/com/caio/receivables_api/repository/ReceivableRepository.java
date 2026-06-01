package com.caio.receivables_api.repository;

import com.caio.receivables_api.model.entity.Receivable;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface ReceivableRepository extends JpaRepository<Receivable, UUID> {
}
