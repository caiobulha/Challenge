package com.caio.receivables_api.dto.response;

import com.caio.receivables_api.model.enums.ReceivableType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class StatementResponse {
    private UUID transactionId;
    private BigDecimal presentValue;
    private BigDecimal baseRate;
    private BigDecimal spread;
    private BigDecimal exchangeRateUsed;
    private BigDecimal netValueBrl;
    private LocalDateTime calculatedAt;

    private UUID receivableId;
    private ReceivableType receivableType;
    private BigDecimal faceValue;
    private String currency;
    private String assignor;
    private LocalDate dueDate;
}
