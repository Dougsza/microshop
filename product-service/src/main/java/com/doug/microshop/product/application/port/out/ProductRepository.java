package com.doug.microshop.product.application.port.out;

import com.doug.microshop.product.domain.Product;
import java.util.List;

public interface ProductRepository {
    Product save(Product product);

    List<Product> findAll();
}