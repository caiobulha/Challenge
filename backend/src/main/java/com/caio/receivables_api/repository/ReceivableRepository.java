package com.caio.receivables_api.repository;

import com.caio.receivables_api.model.entity.Receivable;
import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;

import java.util.Optional;
import java.util.UUID;

public interface ReceivableRepository extends JpaRepository<Receivable, UUID> {

    // SELECT ... FOR UPDATE — trava a linha até o fim da transaction, evitando precificação duplicada concorrente (step 2.2)
    //Aparentemente, e como se fosse criado uma queue para consultas no MESMO recebivel, entao se 2 requests vierem para a mesma linha do banco, o sistema executa o que veio primeiro, primeiro, depois o segundo
    //Essa "queue" nao e para a tabela, mas sim para cada linha
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("SELECT r FROM Receivable r WHERE r.id = :id")
    Optional<Receivable> findByIdForUpdate(UUID id);
}
