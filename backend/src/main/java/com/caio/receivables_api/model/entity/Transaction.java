package com.caio.receivables_api.model.entity;

import jakarta.persistence.*;
import lombok.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "transactions")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Transaction {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    // Snapshot: FK para o recebível, mas os parâmetros do cálculo são copiados aqui
    // Isso garante que o histórico não muda mesmo se o câmbio for atualizado
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "receivable_id", nullable = false)
    private Receivable receivable;

    @Column(name = "present_value", nullable = false, precision = 15, scale = 4)
    private BigDecimal presentValue;

    @Column(name = "base_rate", nullable = false, precision = 10, scale = 6)
    private BigDecimal baseRate;

    @Column(name = "spread", nullable = false, precision = 10, scale = 6)
    private BigDecimal spread;

    // Câmbio no momento do cálculo — snapshot, não referência
    @Column(name = "exchange_rate_used", nullable = false, precision = 15, scale = 6)
    private BigDecimal exchangeRateUsed;

    @Column(name = "net_value_brl", nullable = false, precision = 15, scale = 4)
    private BigDecimal netValueBrl;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }
}
