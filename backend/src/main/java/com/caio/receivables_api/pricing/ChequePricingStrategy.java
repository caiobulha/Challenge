package com.caio.receivables_api.pricing;

import com.caio.receivables_api.model.enums.ReceivableType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;

@Component
public class ChequePricingStrategy implements PricingStrategy {

    private static final BigDecimal SPREAD = new BigDecimal("0.025000");

    @Override
    public ReceivableType getType() {
        return ReceivableType.CHEQUE;
    }

    @Override
    public BigDecimal getSpread() {
        return SPREAD;
    }
}
