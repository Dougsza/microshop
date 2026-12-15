package com.doug.microshop.product.application.port.out;

import com.doug.microshop.product.domain.Product;
import java.util.Optional;
import java.util.List;
import com.doug.microshop.product.application.pagination.Pagination;
import com.doug.microshop.product.application.query.ProductFilters;
import com.doug.microshop.product.application.pagination.PageResult;

public interface ProductRepository {
    Product save(Product product);

    boolean existsByNameIgnoreCase(String name);

    List<Product> findAll();

    PageResult<Product> findAll(ProductFilters filters, Pagination pagination);

    Optional<Product> findById(Long id);

    Product update(Product product);

    void deleteById(Long id);
}