package com.doug.microshop.product.application;


import java.math.BigDecimal;
import java.util.Optional;

import com.doug.microshop.product.application.exception.ProductNotFoundException;
import com.doug.microshop.product.application.port.out.ProductRepository;
import com.doug.microshop.product.domain.Product;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.mockito.ArgumentCaptor;
import com.doug.microshop.product.application.exception.ProductConflictException;

public class UpdateProductTest {

    @Test
    void updatesExistingProduct() {
        ProductRepository repository =
                Mockito.mock(ProductRepository.class);

        Mockito.when(repository.findById(1L))
                .thenReturn(Optional.of(new Product(
                        1L,
                        "Notebook antigo",
                        "Descrição antiga",
                        new BigDecimal("3000.00"),
                        "Informática",
                        5
                )));

        Product updatedProduct = new Product(
                1L,
                "Notebook atualizado",
                "Descrição atualizada",
                new BigDecimal("3500.00"),
                "Informática",
                10
        );

        Mockito.when(repository.update(Mockito.any(Product.class)))
                .thenReturn(updatedProduct);

        UpdateProduct useCase = new UpdateProduct(repository);

        Product result = useCase.execute(
                1L,
                "Notebook atualizado",
                "Descrição atualizada",
                new BigDecimal("3500.00"),
                "Informática",
                10
        );

        Assertions.assertEquals(updatedProduct, result);

        ArgumentCaptor<Product> captor =
                ArgumentCaptor.forClass(Product.class);

        Mockito.verify(repository).update(captor.capture());

        Product persistedProduct = captor.getValue();

        Assertions.assertAll(
                () -> Assertions.assertEquals(
                        1L,
                        persistedProduct.getId()
                ),
                () -> Assertions.assertEquals(
                        "Notebook atualizado",
                        persistedProduct.getName()
                ),
                () -> Assertions.assertEquals(
                        "Descrição atualizada",
                        persistedProduct.getDescription()
                ),
                () -> Assertions.assertEquals(
                        new BigDecimal("3500.00"),
                        persistedProduct.getPrice()
                ),
                () -> Assertions.assertEquals(
                        "Informática",
                        persistedProduct.getCategory()
                ),
                () -> Assertions.assertEquals(
                        10,
                        persistedProduct.getQuantityAvailable()
                )
        );
    }

    @Test
    void throwsWhenProductDoesNotExist() {
        ProductRepository repository =
                Mockito.mock(ProductRepository.class);

        Mockito.when(repository.findById(99L))
                .thenReturn(Optional.empty());

        UpdateProduct useCase = new UpdateProduct(repository);

        Assertions.assertThrows(
                ProductNotFoundException.class,
                () -> useCase.execute(
                        99L,
                        "Notebook",
                        "Descrição",
                        new BigDecimal("3500.00"),
                        "Informática",
                        10
                )
        );

        Mockito.verify(repository, Mockito.never())
                .update(Mockito.any());
    }

    @Test
    void rejectsNameAlreadyUsedByAnotherProduct() {
        ProductRepository repository =
                Mockito.mock(ProductRepository.class);

        Mockito.when(repository.findById(1L))
                .thenReturn(Optional.of(new Product(
                        1L,
                        "Notebook",
                        "Descrição antiga",
                        new BigDecimal("3000.00"),
                        "Informática",
                        5
                )));

        Mockito.when(repository.existsByNameIgnoreCase("MOUSE"))
                .thenReturn(true);

        UpdateProduct useCase = new UpdateProduct(repository);

        Assertions.assertThrows(
                ProductConflictException.class,
                () -> useCase.execute(
                        1L,
                        "MOUSE",
                        "Descrição nova",
                        new BigDecimal("3500.00"),
                        "Informática",
                        10
                )
        );

        Mockito.verify(repository, Mockito.never())
                .update(Mockito.any());
    }
}
