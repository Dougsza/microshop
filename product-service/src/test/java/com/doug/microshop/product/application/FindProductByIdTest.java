package com.doug.microshop.product.application;

import java.math.BigDecimal;
import java.util.Optional;

import com.doug.microshop.product.application.exception.ProductNotFoundException;
import com.doug.microshop.product.application.port.out.ProductRepository;
import com.doug.microshop.product.domain.Product;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

class FindProductByIdTest {

    @Test
    void findsExistingProductById() {
        ProductRepository repository =
                Mockito.mock(ProductRepository.class);

        Product product = new Product(
                1L,
                "Notebook",
                "Notebook para trabalho",
                new BigDecimal("3500.00"),
                "Informática",
                10
        );

        Mockito.when(repository.findById(1L))
                .thenReturn(Optional.of(product));

        FindProductById useCase = new FindProductById(repository);

        Product result = useCase.execute(1L);

        Assertions.assertEquals(product, result);
        Mockito.verify(repository).findById(1L);
    }

    @Test
    void throwsWhenProductDoesNotExist() {
        ProductRepository repository =
                Mockito.mock(ProductRepository.class);

        Mockito.when(repository.findById(99L))
                .thenReturn(Optional.empty());

        FindProductById useCase = new FindProductById(repository);

        ProductNotFoundException exception = Assertions.assertThrows(
                ProductNotFoundException.class,
                () -> useCase.execute(99L)
        );

        Assertions.assertEquals(
                "Produto não encontrado: 99",
                exception.getMessage()
        );
    }
}