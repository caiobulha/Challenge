package com.caio.receivables_api.dto.response;

import java.util.List;

public record PagedResponse<T>(
        List<T> content,
        int page,
        int pageSize,
        long total,
        int totalPages
) {}
