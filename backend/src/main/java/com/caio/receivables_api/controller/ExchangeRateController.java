package com.caio.receivables_api.controller;

import com.caio.receivables_api.dto.request.UpdateExchangeRateRequest;
import com.caio.receivables_api.dto.response.ExchangeRateResponse;
import com.caio.receivables_api.service.ExchangeRateService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/exchange-rates")
@RequiredArgsConstructor
public class ExchangeRateController {

    private final ExchangeRateService exchangeRateService;

    // GET /exchange-rates/current             → todas as taxas mais recentes por par
    // GET /exchange-rates/current?from=USD&to=BRL → taxa mais recente para o par específico
    @GetMapping("/current")
    public ResponseEntity<?> getCurrent(
            @RequestParam(required = false) String from,
            @RequestParam(required = false) String to) {
        if (from != null && to != null) {
            return ResponseEntity.ok(exchangeRateService.getCurrent(from, to));
        }
        return ResponseEntity.ok(exchangeRateService.getAllCurrent());
    }

    // PUT /exchange-rates → insere nova taxa (histórico preservado)
    @PutMapping
    public ResponseEntity<ExchangeRateResponse> update(@Valid @RequestBody UpdateExchangeRateRequest request) {
        return ResponseEntity.ok(exchangeRateService.update(request));
    }
}
