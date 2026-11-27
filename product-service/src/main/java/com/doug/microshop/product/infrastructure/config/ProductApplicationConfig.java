package com.doug.microshop.product.infrastructure.config;

import com.doug.microshop.product.application.CreateProduct;
import com.doug.microshop.product.application.ListProducts;
import com.doug.microshop.product.application.port.out.ProductRepository;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class ProductApplicationConfig {

    @Bean
    public CreateProduct createProduct(ProductRepository productRepository) {
        return new CreateProduct(productRepository);
    }

    @Bean
    public ListProducts listProducts(ProductRepository productRepository) {
        return new ListProducts(productRepository);
    }
}