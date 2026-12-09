package com.doug.microshop.product.application.query;

public record ProductFilters(String name, String category) {

    public ProductFilters {
        name = normalize(name);
        category = normalize(category);
    }

    private static String normalize(String value) {
        if (value == null || value.isBlank()) {
            return null;
        }
        return value.trim();
    }
}

