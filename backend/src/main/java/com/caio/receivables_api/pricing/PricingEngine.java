package com.caio.receivables_api.pricing;

import com.caio.receivables_api.model.enums.ReceivableType;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.Collectors;

@Component
public class PricingEngine {

    private static final int MONEY_SCALE = 4;

    private final Map<ReceivableType, PricingStrategy> strategies;

    //Spring automaticamente procura componentes que implementem PricingStrategy e coloca nessa lista
    public PricingEngine(List<PricingStrategy> strategyList) {
        //Transforma a lista em um Map<Receivable, PricingStrategy>, as chaves nesse caso serao DUPLICATA E CHEQUE, e cada um apontara para uma funcao
        strategies = strategyList.stream()
                .collect(Collectors.toMap(PricingStrategy::getType, Function.identity()));
    }

    /**
     * VP = VF / (1 + Taxa Base + Spread)^(prazo_em_meses)
     * onde prazo_em_meses = termInDays / 30 (juros compostos, taxa a.m.)
     */
    public PricingResult calculate(BigDecimal faceValue, int termInDays, BigDecimal baseRate, ReceivableType type) {
        PricingStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalArgumentException("No pricing strategy registered for type: " + type);
        }

        BigDecimal spread = strategy.getSpread();
        double prazoMeses = (double) termInDays / 30.0;
        double rate = baseRate.add(spread).doubleValue();
        // Math.pow é necessário pois BigDecimal.pow() só aceita expoente inteiro
        double divisor = Math.pow(1.0 + rate, prazoMeses);

        BigDecimal presentValue = faceValue.divide(BigDecimal.valueOf(divisor), MONEY_SCALE, RoundingMode.HALF_UP);

        return new PricingResult(presentValue, spread);
    }
}
