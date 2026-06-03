package com.caio.receivables_api.dto.request;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.Data;

import java.math.BigDecimal;

@Data
@Schema(description = "Dados para registrar uma nova taxa de câmbio")
public class UpdateExchangeRateRequest {

    @Schema(description = "Moeda de origem (ISO 4217)", example = "USD")
    @NotBlank(message = "fromCurrency is required")
    @Size(min = 3, max = 3, message = "fromCurrency must be a 3-letter currency code")
    private String fromCurrency;

    @Schema(description = "Moeda de destino (ISO 4217)", example = "BRL")
    @NotBlank(message = "toCurrency is required")
    @Size(min = 3, max = 3, message = "toCurrency must be a 3-letter currency code")
    private String toCurrency;

    @Schema(description = "Quanto 1 unidade de fromCurrency vale em toCurrency", example = "5.7823")
    @NotNull(message = "rate is required")
    @DecimalMin(value = "0.000001", message = "rate must be greater than zero")
    private BigDecimal rate;
}

