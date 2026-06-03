package com.caio.receivables_api.dto.response;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Builder;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

@Data
@Builder
@Schema(description = "Taxa de câmbio registrada no sistema")
public class ExchangeRateResponse {
    @Schema(example = "7c9e6679-7425-40de-944b-e07fc1f90ae7")
    private UUID id;
    @Schema(example = "USD")
    private String fromCurrency;
    @Schema(example = "BRL")
    private String toCurrency;
    @Schema(description = "Quanto 1 unidade de fromCurrency vale em toCurrency", example = "5.7823")
    private BigDecimal rate;
    @Schema(example = "2026-06-01T10:30:00")
    private LocalDateTime recordedAt;
}

