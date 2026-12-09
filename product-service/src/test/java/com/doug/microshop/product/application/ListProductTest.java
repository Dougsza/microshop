package com.doug.microshop.product.application;

import java.math.BigDecimal;
import java.util.List;

import com.doug.microshop.product.application.pagination.PageResult;
import com.doug.microshop.product.application.pagination.Pagination;
import com.doug.microshop.product.application.query.ProductFilters;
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

    @Test
    void returnsPagedProductsProvidedByRepository() {
        Product notebook = new Product(
                1L,
                "Notebook",
                "Notebook para trabalho",
                new BigDecimal("3500.00"),
                "Informática",
                10
        );
        ProductFilters filters = new ProductFilters("Note", "Infor");
        Pagination pagination = new Pagination(0, 10, "name", "asc");
        PageResult<Product> page = new PageResult<>(
                List.of(notebook),
                0,
                10,
                1,
                1,
                true,
                true
        );

        Mockito.when(productRepository.findAll(filters, pagination)).thenReturn(page);

        ListProducts listProducts = new ListProducts(productRepository);
        PageResult<Product> result = listProducts.execute(filters, pagination);

        Assertions.assertEquals(1, result.content().size());
        Assertions.assertEquals(1, result.totalElements());
        Assertions.assertSame(notebook, result.content().getFirst());
        Mockito.verify(productRepository).findAll(filters, pagination);
    }

    @Test
    void rejectsInvalidPaginationParameters() {
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new Pagination(-1, 20, "name", "asc")
        );
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new Pagination(0, 101, "name", "asc")
        );
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new Pagination(0, 20, "unknown", "asc")
        );
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new Pagination(0, 20, "name", "sideways")
        );
    }

}