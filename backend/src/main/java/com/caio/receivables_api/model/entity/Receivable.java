package com.caio.receivables_api.model.entity;

import com.caio.receivables_api.model.enums.ReceivableStatus;
import com.caio.receivables_api.model.enums.ReceivableType;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.BatchSize;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Entity
@Table(name = "receivables")
@BatchSize(size = 25)
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Receivable {

    @Id
    @GeneratedValue(strategy = GenerationType.UUID)
    private UUID id;

    @Enumerated(EnumType.STRING)
    @Column(name = "type", nullable = false, length = 20)
    private ReceivableType type;

    // BigDecimal garante precisão financeira — nunca usar Double ou Float
    @Column(name = "face_value", nullable = false, precision = 15, scale = 4)
    private BigDecimal faceValue;

    @Column(name = "currency", nullable = false, length = 3)
    @Builder.Default
    private String currency = "BRL";

    @Column(name = "due_date", nullable = false)
    private LocalDate dueDate;

    @Column(name = "assignor", nullable = false)
    private String assignor;

    @Enumerated(EnumType.STRING)
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private ReceivableStatus status = ReceivableStatus.PENDING;

    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;

    @Column(name = "updated_at", nullable = false)
    private LocalDateTime updatedAt;

    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
    }

    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
    }
}
