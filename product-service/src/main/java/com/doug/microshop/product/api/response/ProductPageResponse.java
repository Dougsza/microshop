package com.doug.microshop.product.api.response;

import java.util.List;

public record ProductPageResponse<T>(
        List<T> content,
        int page,
        int size,
        long totalElements,
        int totalPages,
        boolean first,
        boolean last
) {
}

