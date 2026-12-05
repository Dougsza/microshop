package com.doug.microshop.product.application;

import java.util.List;

import com.doug.microshop.product.application.port.out.ProductRepository;
import com.doug.microshop.product.domain.Product;
import org.springframework.stereotype.Service;

@Service
public class ListProducts {
    private final ProductRepository productRepository;

    public ListProducts(ProductRepository productRepository) {
        this.productRepository = productRepository;
    }

    public List<Product> execute() {
        return productRepository.findAll();
    }
}