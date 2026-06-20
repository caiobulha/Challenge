package com.caio.receivables_api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@Schema(description = "Resultado de uma precificação — snapshot imutável com todos os parâmetros usados no cálculo")
public class TransactionResponse {
    @Schema(example = "7c9e6679-7425-40de-944b-e07fc1f90ae7")
    private UUID id;
    @Schema(example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
    private UUID receivableId;
    @Schema(example = "10000.00")
    private BigDecimal faceValue;
    @Schema(example = "BRL")
    private String currency;
    @Schema(description = "Valor presente: VP = VF / (1 + Taxa Base + Spread)^(prazo_em_meses), onde prazo_em_meses = prazo_em_dias / 30", example = "9756.0978")
    private BigDecimal presentValue;
    @Schema(description = "Taxa Selic vigente no momento da precificação", example = "0.0100")
    private BigDecimal baseRate;
    @Schema(description = "Spread por tipo: DUPLICATA=0.015, CHEQUE=0.025", example = "0.0150")
    private BigDecimal spread;
    @Schema(description = "Taxa de câmbio utilizada (1.0 para recebíveis BRL)", example = "1.0000")
    private BigDecimal exchangeRateUsed;
    @Schema(description = "Valor presente em BRL após conversão cambial", example = "9756.0978")
    private BigDecimal netValueBrl;
    @Schema(example = "2026-06-01T10:30:00")
    private LocalDateTime calculatedAt;
}

