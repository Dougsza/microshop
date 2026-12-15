package com.doug.microshop.product.infrastructure.persistence;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface SpringDataProductRepository
        extends JpaRepository<ProductEntity, Long> {

    boolean existsByNameIgnoreCase(String name);

    @Query("""
            SELECT product FROM ProductEntity product
            WHERE (:name IS NULL OR LOWER(product.name) LIKE LOWER(CONCAT('%', :name, '%')))
              AND (:category IS NULL OR LOWER(product.category) LIKE LOWER(CONCAT('%', :category, '%')))
            """)
    Page<ProductEntity> search(
            @Param("name") String name,
            @Param("category") String category,
            Pageable pageable
    );
}