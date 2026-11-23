package com.doug.microshop.product.application;

import java.math.BigDecimal;
import java.util.List;

import com.doug.microshop.product.application.port.out.ProductRepository;
import com.doug.microshop.product.domain.Product;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

@ExtendWith(MockitoExtension.class)
public class ListProductTest {

    @Mock
    private ProductRepository productRepository;

    @Test
    void returnsProductsProvidedByRepository(){
        Product notebook = new Product(
                "Notebook",
                "Notebook para trabalho",
                new BigDecimal("3500.00"),
                "Informática",
                10
        );
        Product mouse = new Product(
                "Mouse",
                "Mouse sem fio",
                new BigDecimal("120.00"),
                "Acessórios",
                25
        );
        List<Product> products = List.of(notebook, mouse);

        Mockito.when(productRepository.findAll()).thenReturn(products);

        ListProducts listProducts = new ListProducts(productRepository);

        List<Product> result = listProducts.execute();

        Assertions.assertEquals(2, result.size());
        Assertions.assertSame(notebook, result.get(0));
        Assertions.assertSame(mouse, result.get(1));
        Mockito.verify(productRepository).findAll();
    }

    @Test
    void returnsEmptyListWhenRepositoryHasNoProducts(){
        Mockito.when(productRepository.findAll()).thenReturn(List.of());

        ListProducts listproducts = new ListProducts(productRepository);

        List<Product> result = listproducts.execute();

        Assertions.assertTrue(result.isEmpty());
        Mockito.verify(productRepository).findAll();

    }
}
