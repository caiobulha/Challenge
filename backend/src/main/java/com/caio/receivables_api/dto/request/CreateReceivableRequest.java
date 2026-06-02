package com.caio.receivables_api.dto.request;

import com.caio.receivables_api.model.enums.ReceivableType;
import jakarta.validation.constraints.*;
import lombok.Data;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
public class CreateReceivableRequest {

    @NotNull(message = "type is required")
    private ReceivableType type;

    @NotNull(message = "faceValue is required")
    @DecimalMin(value = "0.01", message = "faceValue must be greater than zero")
    private BigDecimal faceValue;

    @NotBlank(message = "currency is required")
    @Size(min = 3, max = 3, message = "currency must be a 3-letter currency code")
    private String currency;

    @NotNull(message = "dueDate is required")
    @Future(message = "dueDate must be a future date")
    private LocalDate dueDate;

    @NotBlank(message = "assignor is required")
    private String assignor;
}
