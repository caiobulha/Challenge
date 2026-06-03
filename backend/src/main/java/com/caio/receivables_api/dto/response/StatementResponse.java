package com.caio.receivables_api.dto.response;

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
@Schema(description = "Entrada do extrato — combina dados da transação com dados do recebível precificado")
public class StatementResponse {
    @Schema(example = "7c9e6679-7425-40de-944b-e07fc1f90ae7")
    private UUID transactionId;
    @Schema(description = "Valor presente calculado no momento da precificação", example = "9756.0978")
    private BigDecimal presentValue;
    @Schema(example = "0.0100")
    private BigDecimal baseRate;
    @Schema(description = "Spread aplicado: DUPLICATA=0.015, CHEQUE=0.025", example = "0.0150")
    private BigDecimal spread;
    @Schema(description = "Taxa de câmbio usada (1.0 para BRL)", example = "5.7823")
    private BigDecimal exchangeRateUsed;
    @Schema(description = "Valor presente convertido para BRL", example = "56356.8902")
    private BigDecimal netValueBrl;
    @Schema(example = "2026-06-01T10:30:00")
    private LocalDateTime calculatedAt;

    @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID receivableId;
    @Schema(example = "CHEQUE")
    private ReceivableType receivableType;
    @Schema(example = "10000.00")
    private BigDecimal faceValue;
    @Schema(example = "USD")
    private String currency;
    @Schema(example = "Empresa XYZ S.A.")
    private String assignor;
    @Schema(example = "2026-12-31")
    private LocalDate dueDate;
}
