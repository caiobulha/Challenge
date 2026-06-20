package com.caio.receivables_api.controller;

import com.caio.receivables_api.dto.request.CreateReceivableRequest;
import com.caio.receivables_api.dto.response.ReceivableResponse;
import com.caio.receivables_api.dto.response.TransactionResponse;
import com.caio.receivables_api.service.PricingService;
import com.caio.receivables_api.service.ReceivableService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.media.Content;
import io.swagger.v3.oas.annotations.media.Schema;
import io.swagger.v3.oas.annotations.responses.ApiResponse;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.tags.Tag;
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
@Tag(name = "Receivables", description = "Gerenciamento de recebíveis (DUPLICATA e CHEQUE)")
public class ReceivableController {

    private final ReceivableService receivableService;
    private final PricingService pricingService;

    @Operation(summary = "Cadastrar recebível", description = "Registra um novo recebível DUPLICATA ou CHEQUE no sistema")
    @ApiResponses({
        @ApiResponse(responseCode = "201", description = "Recebível cadastrado com sucesso"),
        @ApiResponse(responseCode = "400", description = "Dados inválidos na requisição", content = @Content(schema = @Schema(hidden = true)))
    })
    @PostMapping
    public ResponseEntity<ReceivableResponse> create(@Valid @RequestBody CreateReceivableRequest request) {
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(receivableService.create(request));
    }

    @Operation(summary = "Listar recebíveis", description = "Retorna todos os recebíveis paginados, ordenados por data de criação")
    @ApiResponse(responseCode = "200", description = "Lista de recebíveis")
    @GetMapping
    public ResponseEntity<Page<ReceivableResponse>> findAll(
            @PageableDefault(size = 10, sort = "createdAt") Pageable pageable) {
        return ResponseEntity.ok(receivableService.findAll(pageable));
    }

    @Operation(summary = "Buscar recebível por ID")
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Recebível encontrado"),
        @ApiResponse(responseCode = "404", description = "Recebível não encontrado", content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "400", description = "ID com formato inválido", content = @Content(schema = @Schema(hidden = true)))
    })
    @GetMapping("/{id}")
    public ResponseEntity<ReceivableResponse> findById(
            @Parameter(description = "UUID do recebível", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id) {
        return ResponseEntity.ok(receivableService.findById(id));
    }

    @Operation(
        summary = "Precificar recebível",
        description = """
                Calcula o valor presente usando VP = VF / (1 + Taxa Base + Spread)^(prazo_em_meses), onde prazo_em_meses = prazo_em_dias / 30.
                - DUPLICATA: spread de 1,5%
                - CHEQUE: spread de 2,5%

                Recebíveis em moeda estrangeira são convertidos para BRL pela última taxa de câmbio registrada.
                Um recebível não pode ser precificado duas vezes (operação idempotente).
                """
    )
    @ApiResponses({
        @ApiResponse(responseCode = "200", description = "Precificação realizada com sucesso"),
        @ApiResponse(responseCode = "404", description = "Recebível não encontrado", content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "409", description = "Recebível já foi precificado", content = @Content(schema = @Schema(hidden = true))),
        @ApiResponse(responseCode = "422", description = "Data de vencimento no passado", content = @Content(schema = @Schema(hidden = true)))
    })
    @PostMapping("/{id}/price")
    public ResponseEntity<TransactionResponse> price(
            @Parameter(description = "UUID do recebível a precificar", example = "3fa85f64-5717-4562-b3fc-2c963f66afa6")
            @PathVariable UUID id) {
        return ResponseEntity.ok(pricingService.price(id));
    }
}

