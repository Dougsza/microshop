package com.doug.microshop.product.application;

import java.math.BigDecimal;

import com.doug.microshop.product.application.port.out.ProductRepository;
import com.doug.microshop.product.domain.Product;
import org.springframework.stereotype.Service;
import com.doug.microshop.product.application.exception.ProductConflictException;

@Service
public class CreateProduct {
    private final ProductRepository productRepository;

    public CreateProduct(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product execute(
            String name,
            String description,
            BigDecimal price,
            String category,
            int quantityAvailable
    ) {
        Product product = new Product(
                name,
                description,
                price,
                category,
                quantityAvailable
        );

        if (productRepository.existsByNameIgnoreCase(product.getName())) {
            throw new ProductConflictException(product.getName());
        }
        return productRepository.save(product);
    }
}