package com.caio.receivables_api.dto.response;

import com.caio.receivables_api.model.enums.ReceivableStatus;
import com.caio.receivables_api.model.enums.ReceivableType;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
public class ReceivableResponse {
    private UUID id;
    private ReceivableType type;
    private BigDecimal faceValue;
    private String currency;
    private LocalDate dueDate;
    private String assignor;
    private ReceivableStatus status;
    private LocalDateTime createdAt;
}
