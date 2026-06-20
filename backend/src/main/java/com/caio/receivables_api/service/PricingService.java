package com.caio.receivables_api.service;

import com.caio.receivables_api.dto.response.TransactionResponse;
import com.caio.receivables_api.exception.BusinessException;
import com.caio.receivables_api.exception.ResourceNotFoundException;
import com.caio.receivables_api.model.entity.ExchangeRate;
import com.caio.receivables_api.model.entity.Receivable;
import com.caio.receivables_api.model.entity.Transaction;
import com.caio.receivables_api.model.enums.ReceivableStatus;
import com.caio.receivables_api.pricing.PricingEngine;
import com.caio.receivables_api.pricing.PricingResult;
import com.caio.receivables_api.repository.ExchangeRateRepository;
import com.caio.receivables_api.repository.ReceivableRepository;
import com.caio.receivables_api.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class PricingService {

    private static final BigDecimal BRL_EXCHANGE_RATE = BigDecimal.ONE;
    private static final String BRL = "BRL";

    private final ReceivableRepository receivableRepository;
    private final TransactionRepository transactionRepository;
    private final ExchangeRateRepository exchangeRateRepository;
    private final PricingEngine pricingEngine;

    //Definido no application.properties
    @Value("${pricing.base-rate}")
    private BigDecimal baseRate;

    //Transaction requisitada no step 1.5. Faz rollback em qualquer caso de RuntimeException. Normalmente IOExceptions nao caem nesse cenario, se quiser que qualquer excessao cause um rollback, e so parametrizar dessa maneira
    @Transactional(rollbackFor = Exception.class)
    public TransactionResponse price(UUID receivableId) {
        Receivable receivable = receivableRepository.findByIdForUpdate(receivableId)
                .orElseThrow(() -> {
                    log.error("Receivable not found: {}", receivableId);
                    return new ResourceNotFoundException("Receivable not found: " + receivableId);
                });

        if (receivable.getStatus() == ReceivableStatus.PRICED) {
            log.error("Receivable already priced: {}", receivableId);
            throw new BusinessException("Receivable already priced: " + receivableId, HttpStatus.CONFLICT);
        }

        int termInDays = (int) ChronoUnit.DAYS.between(LocalDate.now(), receivable.getDueDate());
        if (termInDays < 1) {
            log.error("Receivable {} has due date in the past: {}", receivableId, receivable.getDueDate());
            throw new BusinessException("Receivable due date is in the past", HttpStatus.UNPROCESSABLE_ENTITY);
        }

        PricingResult result = pricingEngine.calculate(
                receivable.getFaceValue(), termInDays, baseRate, receivable.getType());

        // Conversão cambial aplicada após o cálculo em moeda original
        BigDecimal exchangeRateUsed;
        BigDecimal netValueBrl;

        //Valida se precisa converter
        if (BRL.equalsIgnoreCase(receivable.getCurrency())) {
            exchangeRateUsed = BRL_EXCHANGE_RATE;
            netValueBrl = result.presentValue();
        } else {
            ExchangeRate rate = exchangeRateRepository
                    .findTopByFromCurrencyAndToCurrencyOrderByCreatedAtDesc(receivable.getCurrency(), BRL)
                    .orElseThrow(() -> {
                        log.error("No exchange rate found for {}→BRL", receivable.getCurrency());
                        return new ResourceNotFoundException(
                                "No exchange rate found for " + receivable.getCurrency() + "→BRL");
                    });
            exchangeRateUsed = rate.getRate();
            netValueBrl = result.presentValue().multiply(exchangeRateUsed);
        }

        Transaction transaction = transactionRepository.save(Transaction.builder()
                .receivable(receivable)
                .presentValue(result.presentValue())
                .baseRate(baseRate)
                .spread(result.spread())
                .exchangeRateUsed(exchangeRateUsed)
                .netValueBrl(netValueBrl)
                .build());

        receivable.setStatus(ReceivableStatus.PRICED);
        receivableRepository.save(receivable);

        return toResponse(transaction);
    }

    private TransactionResponse toResponse(Transaction t) {
        return TransactionResponse.builder()
                .id(t.getId())
                .receivableId(t.getReceivable().getId())
                .faceValue(t.getReceivable().getFaceValue())
                .currency(t.getReceivable().getCurrency())
                .presentValue(t.getPresentValue())
                .baseRate(t.getBaseRate())
                .spread(t.getSpread())
                .exchangeRateUsed(t.getExchangeRateUsed())
                .netValueBrl(t.getNetValueBrl())
                .calculatedAt(t.getCreatedAt())
                .build();
    }
}
