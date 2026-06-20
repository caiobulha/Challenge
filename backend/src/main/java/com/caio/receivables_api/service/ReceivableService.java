package com.caio.receivables_api.service;

import com.caio.receivables_api.dto.request.CreateReceivableRequest;
import com.caio.receivables_api.dto.response.ReceivableResponse;
import com.caio.receivables_api.exception.ResourceNotFoundException;
import com.caio.receivables_api.model.entity.Receivable;
import com.caio.receivables_api.repository.ReceivableRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Slf4j
@Service
@RequiredArgsConstructor
public class ReceivableService {

    private final ReceivableRepository receivableRepository;

    public ReceivableResponse create(CreateReceivableRequest request) {
        Receivable receivable = Receivable.builder()
                .type(request.getType())
                .faceValue(request.getFaceValue())
                .currency(request.getCurrency())
                .dueDate(request.getDueDate())
                .assignor(request.getAssignor())
                .build();

        return toResponse(receivableRepository.save(receivable));
    }

    public ReceivableResponse findById(UUID id) {
        Receivable receivable = receivableRepository.findById(id)
                .orElseThrow(() -> {
                    log.error("Receivable not found: {}", id);
                    return new ResourceNotFoundException("Receivable not found: " + id);
                });
        return toResponse(receivable);
    }

    public Page<ReceivableResponse> findAll(Pageable pageable) {
        return receivableRepository.findAll(pageable).map(this::toResponse);
    }

    // Mapeamento manual entity → DTO (evita dependência de MapStruct para esse contexto)
    private ReceivableResponse toResponse(Receivable receivable) {
        return ReceivableResponse.builder()
                .id(receivable.getId())
                .type(receivable.getType())
                .faceValue(receivable.getFaceValue())
                .currency(receivable.getCurrency())
                .dueDate(receivable.getDueDate())
                .assignor(receivable.getAssignor())
                .status(receivable.getStatus())
                .createdAt(receivable.getCreatedAt())
                .build();
    }
}
