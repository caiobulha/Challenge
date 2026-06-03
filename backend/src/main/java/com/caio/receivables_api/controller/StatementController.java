package com.caio.receivables_api.controller;

import com.caio.receivables_api.dto.response.PagedResponse;
import com.caio.receivables_api.dto.response.StatementResponse;
import com.caio.receivables_api.service.StatementService;
import lombok.RequiredArgsConstructor;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;

@RestController
@RequestMapping("/statements")
@RequiredArgsConstructor
public class StatementController {

    private final StatementService statementService;

    // Todos os parâmetros são opcionais — sem filtros retorna todas as transações paginadas
    //Nao sei se retornar todas as transacoes seria uma boa opcao, porem, como nao sei exatamente quem seria o cliente desse sistema, vou manter assim
    @GetMapping
    public ResponseEntity<PagedResponse<StatementResponse>> getStatements(
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @RequestParam(required = false) String assignor,
            @RequestParam(required = false) String currency,
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "10") int pageSize) {

        return ResponseEntity.ok(
                statementService.getStatements(startDate, endDate, assignor, currency, page, pageSize));
    }
}
