package com.doug.microshop.product.application.port.out;

import com.doug.microshop.product.domain.Product;
import java.util.Optional;
import java.util.List;

public interface ProductRepository {
    Product save(Product product);

    List<Product> findAll();

    Optional<Product> findById(Long id);

    Product update(Product product);

    void deleteById(Long id);
}