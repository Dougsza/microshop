package com.doug.microshop.product.application;

import com.doug.microshop.product.application.exception.ProductNotFoundException;
import com.doug.microshop.product.application.port.out.ProductRepository;
import com.doug.microshop.product.domain.Product;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;

import java.util.Optional;

class DeleteProductTest {

    @Test
    void deletesExistingProduct() {
        ProductRepository repository =
                Mockito.mock(ProductRepository.class);

        Mockito.when(repository.findById(1L))
                .thenReturn(Optional.of(Mockito.mock(
                        Product.class
                )));

        DeleteProduct useCase = new DeleteProduct(repository);

        useCase.execute(1L);

        Mockito.verify(repository).deleteById(1L);
    }

    @Test
    void throwsWhenProductDoesNotExist() {
        ProductRepository repository =
                Mockito.mock(ProductRepository.class);

        Mockito.when(repository.findById(99L))
                .thenReturn(Optional.empty());

        DeleteProduct useCase = new DeleteProduct(repository);

        org.junit.jupiter.api.Assertions.assertThrows(
                ProductNotFoundException.class,
                () -> useCase.execute(99L)
        );

        Mockito.verify(repository, Mockito.never())
                .deleteById(Mockito.anyLong());
    }
}