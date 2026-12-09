package com.doug.microshop.product.application.pagination;

import java.util.Set;

public record Pagination(
        int page,
        int size,
        String sort,
        String direction
) {

    private static final Set<String> ALLOWED_SORT_FIELDS = Set.of(
            "id", "name", "description", "price", "category", "quantityAvailable"
    );

    public Pagination {
        if (page < 0) {
            throw new IllegalArgumentException("Página não pode ser negativa.");
        }
        if (size < 1 || size > 100) {
            throw new IllegalArgumentException("Tamanho da página deve estar entre 1 e 100.");
        }

        sort = sort == null || sort.isBlank() ? "name" : sort.trim();
        if (!ALLOWED_SORT_FIELDS.contains(sort)) {
            throw new IllegalArgumentException("Campo de ordenação inválido: " + sort);
        }

        direction = direction == null || direction.isBlank()
                ? "asc"
                : direction.trim().toLowerCase();
        if (!direction.equals("asc") && !direction.equals("desc")) {
            throw new IllegalArgumentException("Direção de ordenação deve ser asc ou desc.");
        }
    }
}

