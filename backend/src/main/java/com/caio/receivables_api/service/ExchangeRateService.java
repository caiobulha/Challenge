package com.caio.receivables_api.service;

import com.caio.receivables_api.dto.request.UpdateExchangeRateRequest;
import com.caio.receivables_api.dto.response.ExchangeRateResponse;
import com.caio.receivables_api.exception.ResourceNotFoundException;
import com.caio.receivables_api.model.entity.ExchangeRate;
import com.caio.receivables_api.repository.ExchangeRateRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
@RequiredArgsConstructor
public class ExchangeRateService {

    private final ExchangeRateRepository exchangeRateRepository;

    public List<ExchangeRateResponse> getAllCurrent() {
        return exchangeRateRepository.findLatestForAllPairs()
                .stream()
                .map(this::toResponse)
                .toList();
    }

    public ExchangeRateResponse getCurrent(String fromCurrency, String toCurrency) {
        ExchangeRate rate = exchangeRateRepository
                .findTopByFromCurrencyAndToCurrencyOrderByCreatedAtDesc(
                        fromCurrency.toUpperCase(), toCurrency.toUpperCase())
                .orElseThrow(() -> new ResourceNotFoundException(
                        "No exchange rate found for " + fromCurrency.toUpperCase() + "→" + toCurrency.toUpperCase()));
        return toResponse(rate);
    }

    // Insere novo registro — histórico é append-only, nunca atualiza linhas anteriores
    public ExchangeRateResponse update(UpdateExchangeRateRequest request) {
        ExchangeRate newRate = ExchangeRate.builder()
                .fromCurrency(request.getFromCurrency().toUpperCase())
                .toCurrency(request.getToCurrency().toUpperCase())
                .rate(request.getRate())
                .build();
        return toResponse(exchangeRateRepository.save(newRate));
    }

    private ExchangeRateResponse toResponse(ExchangeRate rate) {
        return ExchangeRateResponse.builder()
                .id(rate.getId())
                .fromCurrency(rate.getFromCurrency())
                .toCurrency(rate.getToCurrency())
                .rate(rate.getRate())
                .recordedAt(rate.getCreatedAt())
                .build();
    }
}
