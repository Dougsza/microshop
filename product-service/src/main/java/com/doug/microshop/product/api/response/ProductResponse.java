package com.doug.microshop.product.api.response;

import java.math.BigDecimal;

import com.doug.microshop.product.domain.Product;

public record ProductResponse(
        Long id,
        String name,
        String description,
        BigDecimal price,
        String category,
        int quantityAvailable
) {
    public static ProductResponse from(Product product) {
        return new ProductResponse(
                product.getId(),
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCategory(),
                product.getQuantityAvailable()
        );
    }
}