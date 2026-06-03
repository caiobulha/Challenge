package com.caio.receivables_api.dto.response;

import com.caio.receivables_api.model.enums.ReceivableStatus;
import com.caio.receivables_api.model.enums.ReceivableType;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@Schema(description = "Dados de um recebível cadastrado no sistema")
public class ReceivableResponse {
    @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID id;
    @Schema(example = "DUPLICATA")
    private ReceivableType type;
    @Schema(example = "10000.00")
    private BigDecimal faceValue;
    @Schema(example = "BRL")
    private String currency;
    @Schema(example = "2026-12-31")
    private LocalDate dueDate;
    @Schema(example = "Empresa ABC Ltda")
    private String assignor;
    @Schema(example = "PENDING")
    private ReceivableStatus status;
    @Schema(example = "2026-06-01T10:30:00")
    private LocalDateTime createdAt;
}

