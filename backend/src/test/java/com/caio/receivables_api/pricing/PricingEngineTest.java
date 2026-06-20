package com.caio.receivables_api.pricing;

import com.caio.receivables_api.model.enums.ReceivableType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.assertj.core.api.Assertions.*;

class PricingEngineTest {

    private PricingEngine engine;

    @BeforeEach
    void setUp() {
        engine = new PricingEngine(List.of(
                new DuplicataPricingStrategy(),
                new ChequePricingStrategy()
        ));
    }

    // Garante que o spread gravado no PricingResult é o da estratégia DUPLICATA
    @Test
    void duplicataSpreadIs1_5Percent() {
        PricingResult result = engine.calculate(
                new BigDecimal("1000"), 360, BigDecimal.ZERO, ReceivableType.DUPLICATA);

        assertThat(result.spread()).isEqualByComparingTo(new BigDecimal("0.015000"));
    }

    // Garante que o spread gravado no PricingResult é o da estratégia CHEQUE
    @Test
    void chequeSpreadIs2_5Percent() {
        PricingResult result = engine.calculate(
                new BigDecimal("1000"), 360, BigDecimal.ZERO, ReceivableType.CHEQUE);

        assertThat(result.spread()).isEqualByComparingTo(new BigDecimal("0.025000"));
    }

    // Verifica a fórmula VP = VF / (1 + Taxa Base + Spread)^(prazo_em_meses) para DUPLICATA com prazo de 1 ano e taxa base 1% a.m.
    @Test
    void duplicataPresentValueFormula() {
        // VP = 1000 / (1 + 0.01 + 0.015)^12 = 1000 / 1.025^12 = 743.5559
        PricingResult result = engine.calculate(
                new BigDecimal("1000"), 360, new BigDecimal("0.01"), ReceivableType.DUPLICATA);

        assertThat(result.presentValue()).isEqualByComparingTo(new BigDecimal("743.5559"));
    }

    // Verifica a fórmula VP = VF / (1 + Taxa Base + Spread)^(prazo_em_meses) para CHEQUE com prazo de 1 ano e taxa base 1% a.m.
    @Test
    void chequePresentValueFormula() {
        // VP = 1000 / (1 + 0.01 + 0.025)^12 = 1000 / 1.035^12 = 661.7833
        PricingResult result = engine.calculate(
                new BigDecimal("1000"), 360, new BigDecimal("0.01"), ReceivableType.CHEQUE);

        assertThat(result.presentValue()).isEqualByComparingTo(new BigDecimal("661.7833"));
    }

    // Spread maior significa maior desconto, portanto CHEQUE sempre resulta em VP menor que DUPLICATA para os mesmos inputs
    @Test
    void chequeHasLowerPresentValueThanDuplicata() {
        // Spread maior → desconto maior → VP menor para os mesmos inputs
        PricingResult duplicata = engine.calculate(
                new BigDecimal("1000"), 180, new BigDecimal("0.01"), ReceivableType.DUPLICATA);
        PricingResult cheque = engine.calculate(
                new BigDecimal("1000"), 180, new BigDecimal("0.01"), ReceivableType.CHEQUE);

        assertThat(cheque.presentValue()).isLessThan(duplicata.presentValue());
    }

    // Taxa base soma ao spread na fórmula — quanto maior a taxa base, maior o fator de desconto e menor o VP
    @Test
    void higherBaseRateReducesPresentValue() {
        // Taxa base maior → fator maior → VP menor
        PricingResult lowRate = engine.calculate(
                new BigDecimal("1000"), 180, new BigDecimal("0.01"), ReceivableType.DUPLICATA);
        PricingResult highRate = engine.calculate(
                new BigDecimal("1000"), 180, new BigDecimal("0.05"), ReceivableType.DUPLICATA);

        assertThat(highRate.presentValue()).isLessThan(lowRate.presentValue());
    }

    // Se nenhuma estratégia foi registrada para o tipo solicitado, o engine deve falhar com mensagem clara
    @Test
    void unknownTypeThrowsIllegalArgumentException() {
        // Engine sem estratégias registradas simula tipo desconhecido
        PricingEngine emptyEngine = new PricingEngine(List.of());

        assertThatThrownBy(() ->
                emptyEngine.calculate(new BigDecimal("1000"), 30, BigDecimal.ZERO, ReceivableType.DUPLICATA))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("DUPLICATA");
    }
}
