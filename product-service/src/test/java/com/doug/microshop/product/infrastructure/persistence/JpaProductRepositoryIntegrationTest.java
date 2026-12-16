package com.doug.microshop.product.infrastructure.persistence;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;

import java.math.BigDecimal;
import java.util.List;

import com.doug.microshop.product.application.pagination.Pagination;
import com.doug.microshop.product.application.query.ProductFilters;
import com.doug.microshop.product.application.pagination.PageResult;
import com.doug.microshop.product.application.port.out.ProductRepository;
import com.doug.microshop.product.domain.Product;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.data.jpa.test.autoconfigure.DataJpaTest;
import org.springframework.context.annotation.Import;

@DataJpaTest
@Import(JpaProductRepositoryAdapter.class)
class JpaProductRepositoryIntegrationTest {
    @Autowired
    private ProductRepository productRepository;

    @Test
    void savesProductAndReadsItFromDatabase(){
        Product product = new Product(
                "Notebook",
                "Notebook para trabalho",
                new BigDecimal("3500.00"),
                "Informática",
                10
        );

        productRepository.save(product);

        List<Product> products = productRepository.findAll();
        Product result = products.getFirst();

        Assertions.assertAll(
                () -> assertEquals(1, products.size()),
                () -> assertEquals("Notebook", result.getName()),
                () -> assertEquals(
                        "Notebook para trabalho",
                        result.getDescription()
                ),
                () -> assertEquals(
                        new BigDecimal("3500.00"),
                        result.getPrice()
                ),
                () -> assertEquals("Informática", result.getCategory()),
                () -> assertEquals(10, result.getQuantityAvailable())

        );

    }

    @Test
    void saveReturnsProductWithGeneratedId() {
        Product product = new Product(
                "Notebook",
                "Notebook para trabalho",
                new BigDecimal("3500.00"),
                "Informática",
                10
        );

        Product savedProduct = productRepository.save(product);
        Product listedProduct = productRepository.findAll().getFirst();

        Assertions.assertAll(
                () -> Assertions.assertNotNull(savedProduct.getId()),
                () -> Assertions.assertTrue(savedProduct.getId() > 0),
                () -> Assertions.assertEquals(
                        savedProduct.getId(),
                        listedProduct.getId()
                )
        );
    }

    @Test
    void filtersSortsAndPaginatesProductsFromDatabase() {
        productRepository.save(new Product(
                "Notebook",
                "Notebook para trabalho",
                new BigDecimal("3500.00"),
                "Informática",
                10
        ));
        productRepository.save(new Product(
                "Mouse",
                "Mouse sem fio",
                new BigDecimal("150.00"),
                "Acessórios",
                25
        ));

        PageResult<Product> page = productRepository.findAll(
                new ProductFilters("Note", "Infor"),
                new Pagination(0, 1, "name", "asc")
        );

        Assertions.assertAll(
                () -> assertEquals(1, page.content().size()),
                () -> assertEquals(1, page.totalElements()),
                () -> assertEquals(1, page.totalPages()),
                () -> assertEquals("Notebook", page.content().getFirst().getName()),
                () -> assertEquals(true, page.first()),
                () -> assertEquals(true, page.last())
        );
    }

    @Test
    void findsProductByNameIgnoringCase() {
        productRepository.save(new Product(
                "Notebook",
                "Notebook para trabalho",
                new BigDecimal("3500.00"),
                "Informática",
                10
        ));

        Assertions.assertTrue(
                productRepository.existsByNameIgnoreCase("NOTEBOOK")
        );
    }

    @Test
    void returnsFalseWhenProductNameDoesNotExist() {
        Assertions.assertFalse(
                productRepository.existsByNameIgnoreCase("Produto inexistente")
        );
    }
}