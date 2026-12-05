package com.doug.microshop.product.application;

import com.doug.microshop.product.application.exception.ProductNotFoundException;
import com.doug.microshop.product.application.port.out.ProductRepository;
import com.doug.microshop.product.domain.Product;
import org.springframework.stereotype.Service;

@Service
public class FindProductById {

    private final ProductRepository productRepository;

    public FindProductById(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public Product execute(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }
}