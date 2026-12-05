package com.doug.microshop.product.application;

import com.doug.microshop.product.application.exception.ProductNotFoundException;
import com.doug.microshop.product.application.port.out.ProductRepository;
import com.doug.microshop.product.domain.Product;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;

@Service
public class UpdateProduct {
    private final ProductRepository productRepository;

    public UpdateProduct(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product execute(
            Long id,
            String name,
            String description,
            BigDecimal price,
            String category,
            int quantityAvailable
    ) {
        productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));

        Product product = new Product(
                id,
                name,
                description,
                price,
                category,
                quantityAvailable
        );

        return productRepository.update(product);
    }
}