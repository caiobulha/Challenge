package com.caio.receivables_api.dto.request;

import com.caio.receivables_api.model.enums.ReceivableType;
import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Schema(description = "Dados para cadastro de um novo recebível")
public class CreateReceivableRequest {

    @Schema(description = "Tipo do recebível", example = "DUPLICATA", allowableValues = {"DUPLICATA", "CHEQUE"})
    @NotNull(message = "type is required")
    private ReceivableType type;

    @Schema(description = "Valor de face (nominal) do recebível", example = "10000.00")
    @NotNull(message = "faceValue is required")
    @DecimalMin(value = "0.01", message = "faceValue must be greater than zero")
    private BigDecimal faceValue;

    @Schema(description = "Código ISO 4217 da moeda (3 letras)", example = "BRL")
    @NotBlank(message = "currency is required")
    @Size(min = 3, max = 3, message = "currency must be a 3-letter currency code")
    private String currency;

    @Schema(description = "Data de vencimento do recebível (deve ser futura)", example = "2026-12-31")
    @NotNull(message = "dueDate is required")
    @Future(message = "dueDate must be a future date")
    private LocalDate dueDate;

    @Schema(description = "Nome do cedente (emissor do recebível)", example = "Empresa ABC Ltda")
    @NotBlank(message = "assignor is required")
    private String assignor;
}

