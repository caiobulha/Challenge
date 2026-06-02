package com.caio.receivables_api.dto.response;

import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class TransactionResponse {
    private UUID id;
    private UUID receivableId;
    private BigDecimal faceValue;
    private String currency;
    private BigDecimal presentValue;
    private BigDecimal baseRate;
    private BigDecimal spread;
    private BigDecimal exchangeRateUsed;
    private BigDecimal netValueBrl;
    private LocalDateTime calculatedAt;
}
