package com.caio.receivables_api.controller;

import com.caio.receivables_api.dto.request.UpdateExchangeRateRequest;
import com.caio.receivables_api.dto.response.ExchangeRateResponse;
import com.caio.receivables_api.service.ExchangeRateService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/exchange-rates")
@RequiredArgsConstructor
@Tag(name = "Exchange Rates", description = "Gerenciamento de taxas de câmbio — histórico preservado (append-only)")
public class ExchangeRateController {

    private final ExchangeRateService exchangeRateService;

    @Operation(
        summary = "Consultar taxas de câmbio",
        description = """
                Sem parâmetros: retorna a taxa mais recente de todos os pares cadastrados.
                Com `from` e `to`: retorna a taxa mais recente do par específico.
                """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Taxa(s) de câmbio"),
        @ApiResponse(responseCode = "404", description = "Par de moedas não encontrado", content = @Content(schema = @Schema(hidden = true)))
    })
    @GetMapping("/current")
    public ResponseEntity<?> getCurrent(
            @Parameter(description = "Moeda de origem (ISO 4217)", example = "USD")
            @RequestParam(required = false) String from,
            @Parameter(description = "Moeda de destino (ISO 4217)", example = "BRL")
            @RequestParam(required = false) String to) {
        if (from != null && to != null) {
            return ResponseEntity.ok(exchangeRateService.getCurrent(from, to));
        }
        return ResponseEntity.ok(exchangeRateService.getAllCurrent());
    }

    @Operation(
        summary = "Registrar nova taxa de câmbio",
        description = "Insere uma nova taxa para o par informado. O histórico é preservado — cada chamada cria um novo registro."
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Taxa registrada com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos", content = @Content(schema = @Schema(hidden = true)))
    })
    @PutMapping
    public ResponseEntity<ExchangeRateResponse> update(@Valid @RequestBody UpdateExchangeRateRequest request) {
        return ResponseEntity.ok(exchangeRateService.update(request));
    }
}

