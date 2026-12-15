package com.doug.microshop.product.infrastructure.persistence;

import java.util.List;
import java.util.Optional;

import com.doug.microshop.product.application.pagination.Pagination;
import com.doug.microshop.product.application.query.ProductFilters;
import com.doug.microshop.product.application.pagination.PageResult;
import com.doug.microshop.product.application.exception.ProductNotFoundException;
import com.doug.microshop.product.application.port.out.ProductRepository;
import com.doug.microshop.product.domain.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Repository;

@Repository
public class JpaProductRepositoryAdapter implements ProductRepository {

    private final SpringDataProductRepository springDataProductRepository;

    public JpaProductRepositoryAdapter(
            SpringDataProductRepository springDataProductRepository
    ) {
        this.springDataProductRepository = springDataProductRepository;
    }

    @Override
    public Product save(Product product) {
        ProductEntity entity = new ProductEntity(
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCategory(),
                product.getQuantityAvailable()
        );

        ProductEntity savedEntity = springDataProductRepository.save(entity);

        return toDomain(savedEntity);
    }

    @Override
    public List<Product> findAll() {
        return springDataProductRepository.findAll()
                .stream()
                .map(this::toDomain)
                .toList();
    }

    @Override
    public Optional<Product> findById(Long id) {
        return springDataProductRepository.findById(id)
                .map(this::toDomain);
    }

    @Override
    public Product update(Product product) {
        ProductEntity entity = springDataProductRepository
                .findById(product.getId())
                .orElseThrow(() ->
                        new ProductNotFoundException(product.getId())
                );

        // Atualizar os campos da entidade
        entity.update(
                product.getName(),
                product.getDescription(),
                product.getPrice(),
                product.getCategory(),
                product.getQuantityAvailable()
        );

        return toDomain(
                springDataProductRepository.save(entity)
        );
    }

    @Override
    public void deleteById(Long id) {
        springDataProductRepository.deleteById(id);
    }

    @Override
    public PageResult<Product> findAll(
            ProductFilters filters,
            Pagination pagination
    ) {
        Sort.Direction direction = pagination.direction().equalsIgnoreCase("desc")
                ? Sort.Direction.DESC
                : Sort.Direction.ASC;
        PageRequest pageRequest = PageRequest.of(
                pagination.page(),
                pagination.size(),
                Sort.by(direction, pagination.sort())
        );

        Page<ProductEntity> page = springDataProductRepository.search(
                filters.name(),
                filters.category(),
                pageRequest
        );

        return new PageResult<>(
                page.getContent().stream().map(this::toDomain).toList(),
                page.getNumber(),
                page.getSize(),
                page.getTotalElements(),
                page.getTotalPages(),
                page.isFirst(),
                page.isLast()
        );
    }

    @Override
    public boolean existsByNameIgnoreCase(String name) {
        return springDataProductRepository.existsByNameIgnoreCase(name);
    }

    private Product toDomain(ProductEntity entity) {
        return new Product(
                entity.getId(),
                entity.getName(),
                entity.getDescription(),
                entity.getPrice(),
                entity.getCategory(),
                entity.getQuantityAvailable()
        );
    }
}