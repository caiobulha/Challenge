package com.caio.receivables_api.controller;

import com.caio.receivables_api.dto.request.CreateReceivableRequest;
import com.caio.receivables_api.dto.response.ReceivableResponse;
import com.caio.receivables_api.dto.response.TransactionResponse;
import com.caio.receivables_api.service.PricingService;
import com.caio.receivables_api.service.ReceivableService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/receivables")
@RequiredArgsConstructor
public class ReceivableController {

    private final ReceivableService receivableService;
    private final PricingService pricingService;

    // POST /receivables → 201 Created
    @PostMapping
    public ResponseEntity<ReceivableResponse> create(@Valid @RequestBody CreateReceivableRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(receivableService.create(request));
    }

    // GET /receivables?page=0&size=10 → 200 OK
    @GetMapping
    public ResponseEntity<Page<ReceivableResponse>> findAll(
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(receivableService.findAll(pageable));
    }

    // GET /receivables/{id} → 200 OK or 404
    @GetMapping("/{id}")
    public ResponseEntity<ReceivableResponse> findById(@PathVariable UUID id) {
        return ResponseEntity.ok(receivableService.findById(id));
    }

    // POST /receivables/{id}/price → 200 OK or 404/409/422
    @PostMapping("/{id}/price")
    public ResponseEntity<TransactionResponse> price(@PathVariable UUID id) {
        return ResponseEntity.ok(pricingService.price(id));
    }
}
