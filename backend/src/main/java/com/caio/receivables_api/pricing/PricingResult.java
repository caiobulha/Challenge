package com.caio.receivables_api.pricing;

import java.math.BigDecimal;

//Record que permite que o calculate retorne o presentValue e o spread utilizado (para salvar o spread na tabela de transacoes)
public record PricingResult(BigDecimal presentValue, BigDecimal spread) {
}
