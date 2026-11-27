package com.doug.microshop.product.domain;

import java.math.BigDecimal;

public class Product {
    private final String name;
    private final String description;
    private final BigDecimal price;
    private final String category;
    private final int quantityAvailable;
    private final Long id;

    public Product(
            String name,
            String description,
            BigDecimal price,
            String category,
            int quantityAvailable
    ) {
        this(null, name, description, price, category, quantityAvailable);
    }

    public Product(
            Long id,
            String name,
            String description,
            BigDecimal price,
            String category,
            int quantityAvailable
    ) {
        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException("O nome do produto não pode ser vazio");
        }

        if (price == null || price.signum() <= 0) {
            throw new IllegalArgumentException("O preço deve ser maior que zero");
        }

        if (category == null || category.isBlank()) {
            throw new IllegalArgumentException("A categoria não pode ser vazia");
        }

        if (quantityAvailable < 0) {
            throw new IllegalArgumentException(
                    "A quantidade disponível não pode ser negativa"
            );
        }

        this.id = id;
        this.name = name.trim();
        this.description = description == null || description.isBlank()
                ? null
                : description.trim();
        this.price = price;
        this.category = category.trim();
        this.quantityAvailable = quantityAvailable;
    }

    public String getName() {
        return name;
    }

    public String getDescription() {
        return description;
    }

    public BigDecimal getPrice() {
        return price;
    }

    public String getCategory() {
        return category;
    }

    public int getQuantityAvailable() {
        return quantityAvailable;
    }

    public Long getId() { return id; }
}
