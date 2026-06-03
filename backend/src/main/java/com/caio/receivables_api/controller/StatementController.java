package com.caio.receivables_api.controller;

import com.caio.receivables_api.dto.response.PagedResponse;
import com.caio.receivables_api.dto.response.StatementResponse;
import com.caio.receivables_api.service.StatementService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Statements", description = "Extrato paginado de transações de precificação")
public class StatementController {

    private final StatementService statementService;

    // Todos os parâmetros são opcionais — sem filtros retorna todas as transações paginadas
    //Nao sei se retornar todas as transacoes seria uma boa opcao, porem, como nao sei exatamente quem seria o cliente desse sistema, vou manter assim
    @Operation(
        summary = "Consultar extrato de transações",
        description = """
                Retorna transações paginadas com dados de precificação e do recebível vinculado.
                Todos os filtros são opcionais e combinam com AND.
                O campo `assignor` aceita busca parcial (case-insensitive).
                """
    )
    @ApiResponse(responseCode = "200", description = "Extrato retornado com sucesso")
    @GetMapping
    public ResponseEntity<PagedResponse<StatementResponse>> getStatements(
            @Parameter(description = "Data inicial (inclusive)", example = "2026-01-01")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @Parameter(description = "Data final (inclusive)", example = "2026-12-31")
            @RequestParam(required = false) @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate,
            @Parameter(description = "Nome parcial do cedente (case-insensitive)", example = "Empresa ABC")
            @RequestParam(required = false) String assignor,
            @Parameter(description = "Código ISO 4217 da moeda (exato)", example = "USD")
            @RequestParam(required = false) String currency,
            @Parameter(description = "Número da página (base 0)", example = "0")
            @RequestParam(defaultValue = "0") int page,
            @Parameter(description = "Itens por página", example = "10")
            @RequestParam(defaultValue = "10") int pageSize) {

        return ResponseEntity.ok(
                statementService.getStatements(startDate, endDate, assignor, currency, page, pageSize));
    }
}
