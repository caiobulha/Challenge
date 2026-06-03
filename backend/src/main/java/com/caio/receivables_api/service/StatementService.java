package com.caio.receivables_api.service;

import com.caio.receivables_api.dto.response.PagedResponse;
import com.caio.receivables_api.dto.response.StatementResponse;
import com.caio.receivables_api.model.entity.Transaction;
import com.caio.receivables_api.repository.TransactionRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalTime;

@Service
@RequiredArgsConstructor
public class StatementService {

    private final TransactionRepository transactionRepository;

    //readOnly = true deixa a query mais leve, pois o JPA faz um frequente "dirty checking".
    //onde ele fica "vigiando" todos os objetos que serao lidos do banco para ver se houve alguma mudanca.
    //habilitando o readonly, o dirty checking nao ocorre, deixando a query mais leve
    @Transactional(readOnly = true)
    public PagedResponse<StatementResponse> getStatements(
            LocalDate startDate,
            LocalDate endDate,
            String assignor,
            String currency,
            int page,
            int pageSize) {
        
        //O start e end date foram manipulados com o intuito de permitir filtros como esse:
        //WHERE created_at >= '2026-06-15 00:00:00'
        //AND   created_at <= '2026-06-15 23:59:59'        
        //Se fosse enviado startDate e endDate iguais, os dois iriam ficar 00:00 por padrao se n fosse por essa alteracao
        Page<Transaction> result = transactionRepository.findAllWithFilters(
                startDate != null ? startDate.atStartOfDay() : null,
                endDate != null ? endDate.atTime(LocalTime.MAX) : null,
                assignor,
                currency,
                PageRequest.of(page, pageSize, Sort.by(Sort.Direction.DESC, "createdAt"))
        );

        return new PagedResponse<>(
                result.getContent().stream().map(this::toResponse).toList(),
                result.getNumber(),
                result.getSize(),
                result.getTotalElements(),
                result.getTotalPages()
        );
    }

    private StatementResponse toResponse(Transaction t) {
        return StatementResponse.builder()
                .transactionId(t.getId())
                .presentValue(t.getPresentValue())
                .baseRate(t.getBaseRate())
                .spread(t.getSpread())
                .exchangeRateUsed(t.getExchangeRateUsed())
                .netValueBrl(t.getNetValueBrl())
                .calculatedAt(t.getCreatedAt())
                .receivableId(t.getReceivable().getId())
                .receivableType(t.getReceivable().getType())
                .faceValue(t.getReceivable().getFaceValue())
                .currency(t.getReceivable().getCurrency())
                .assignor(t.getReceivable().getAssignor())
                .dueDate(t.getReceivable().getDueDate())
                .build();
    }
}
