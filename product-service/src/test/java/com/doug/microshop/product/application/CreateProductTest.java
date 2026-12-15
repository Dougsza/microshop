package com.doug.microshop.product.application;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;

import java.math.BigDecimal;

import com.doug.microshop.product.application.port.out.ProductRepository;
import com.doug.microshop.product.domain.Product;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import static org.mockito.Mockito.never;

@ExtendWith(MockitoExtension.class)
public class CreateProductTest {
    @Mock
    private ProductRepository productRepository;

    @Test
    void createsAndPersistsProduct() {
        Product savedProduct = new Product(
                "Notebook",
                "Notebook para trabalho",
                new BigDecimal("3500.00"),
                "Informática",
                10
        );

        Mockito.when(productRepository.save(any(Product.class)))
                .thenReturn(savedProduct);

        CreateProduct createProduct = new CreateProduct(productRepository);

        Product result = createProduct.execute(
                "Notebook",
                "Notebook para trabalho",
                new BigDecimal("3500.00"),
                "Informática",
                10
        );

        ArgumentCaptor<Product> productCaptor =
                ArgumentCaptor.forClass(Product.class);

        Mockito.verify(productRepository).save(productCaptor.capture());

        Product productSentToRepository = productCaptor.getValue();

        assertAll(
                () -> assertSame(savedProduct, result),
                () -> assertEquals("Notebook", productSentToRepository.getName()),
                () -> assertEquals(
                        "Notebook para trabalho",
                        productSentToRepository.getDescription()
                ),
                () -> assertEquals(
                        new BigDecimal("3500.00"),
                        productSentToRepository.getPrice()
                ),
                () -> assertEquals(
                        "Informática",
                        productSentToRepository.getCategory()
                ),
                () -> assertEquals(
                        10,
                        productSentToRepository.getQuantityAvailable()
                )
        );
    }

    @Test
    void doesNotPersistProductWhenIsInvalid(){
      CreateProduct createProduct = new CreateProduct(productRepository);

        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> createProduct.execute(
                        "Notebook",
                        "Notebook para trabalho",
                        BigDecimal.ZERO,
                        "Informática",
                        10
                )
        );

        Mockito.verify(productRepository, never()).save(any(Product.class));
    }

    @Test
    void rejectsDuplicateNameIgnoringCase() {
        Mockito.when(productRepository.existsByNameIgnoreCase("NOTEBOOK"))
                .thenReturn(true);

        CreateProduct createProduct = new CreateProduct(productRepository);

        Assertions.assertThrows(
                com.doug.microshop.product.application.exception
                        .ProductConflictException.class,
                () -> createProduct.execute(
                        "NOTEBOOK",
                        "Notebook para trabalho",
                        new BigDecimal("3500.00"),
                        "Informática",
                        10
                )
        );

        Mockito.verify(productRepository, never()).save(any(Product.class));
    }
}
