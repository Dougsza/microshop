package com.doug.microshop.product.application.port.out;

import com.doug.microshop.product.domain.Product;

public interface ProductRepository {
    Product save(Product product);
}