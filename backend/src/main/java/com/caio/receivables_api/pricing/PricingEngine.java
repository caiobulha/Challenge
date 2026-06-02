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

    private static final BigDecimal DAYS_IN_YEAR = new BigDecimal("360");
    private static final int RATE_SCALE = 10;
    private static final int MONEY_SCALE = 4;

    private final Map<ReceivableType, PricingStrategy> strategies;

    //Spring automaticamente procura componentes que implementem PricingStrategy e coloca nessa lista
    public PricingEngine(List<PricingStrategy> strategyList) {
        //Transforma a lista em um Map<Receivable, PricingStrategy>, as chaves nesse caso serao DUPLICATA E CHEQUE, e cada um apontara para uma funcao
        strategies = strategyList.stream()
                .collect(Collectors.toMap(PricingStrategy::getType, Function.identity()));
    }

    /**
     * VP = VF / (1 + (taxa_base + spread) × prazo / 360)
     */
    public PricingResult calculate(BigDecimal faceValue, int termInDays, BigDecimal baseRate, ReceivableType type) {
        //Procura pelo tipo especifico no Map<Receivable, PricingStrategy>
        PricingStrategy strategy = strategies.get(type);
        if (strategy == null) {
            throw new IllegalArgumentException("No pricing strategy registered for type: " + type);
        }

        //Aqui nao e possivel utilizar operadores matematicos, pois estou utilizando BigDecimal (que e uma classe, nao um tipo primitivo)
        //Por mais que seja mais verboso, e o ideal nesse cenario, pois nao tem a imprecisao do tipo primitivo double, por exemplo
        BigDecimal spread = strategy.getSpread();
        BigDecimal factor = baseRate.add(spread)
                .multiply(BigDecimal.valueOf(termInDays))
                .divide(DAYS_IN_YEAR, RATE_SCALE, RoundingMode.HALF_UP);

        BigDecimal presentValue = faceValue.divide(BigDecimal.ONE.add(factor), MONEY_SCALE, RoundingMode.HALF_UP);

        return new PricingResult(presentValue, spread);
    }
}
