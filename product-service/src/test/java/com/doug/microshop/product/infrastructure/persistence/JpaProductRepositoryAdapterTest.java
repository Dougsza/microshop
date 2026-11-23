package com.doug.microshop.product.infrastructure.persistence;


import com.doug.microshop.product.domain.Product;
import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.Mockito;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;

@ExtendWith(MockitoExtension.class)
public class JpaProductRepositoryAdapterTest {
    @Mock
    private  SpringDataProductRepository springDataProductRepository;

    @Test
    void saveMapsDomainProductToEntityAndBack(){
        Product product = new Product(
                "Notebook",
                "Notebook para trabalho",
                new BigDecimal("3500.00"),
                "Informática",
                10
        );

        Mockito.when(springDataProductRepository.save(Mockito.any(ProductEntity.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        JpaProductRepositoryAdapter adapter =
                new JpaProductRepositoryAdapter(springDataProductRepository);

        Product result = adapter.save(product);

        ArgumentCaptor<ProductEntity> entityCaptor =
                ArgumentCaptor.forClass(ProductEntity.class);

        Mockito.verify(springDataProductRepository).save(entityCaptor.capture());

        ProductEntity savedEntity = entityCaptor.getValue();

        Assertions.assertAll(
                () -> Assertions.assertEquals("Notebook", savedEntity.getName()),
                () -> Assertions.assertEquals(
                        "Notebook para trabalho",
                        savedEntity.getDescription()
                ),
                () -> Assertions.assertEquals(
                        new BigDecimal("3500.00"),
                        savedEntity.getPrice()
                ),
                () -> Assertions.assertEquals("Informática", savedEntity.getCategory()),
                () -> Assertions.assertEquals(
                        10,
                        savedEntity.getQuantityAvailable()
                ),
                () -> Assertions.assertEquals("Notebook", result.getName()),
                () -> Assertions.assertEquals(
                        "Notebook para trabalho",
                        result.getDescription()
                ),
                () -> Assertions.assertEquals(
                        new BigDecimal("3500.00"),
                        result.getPrice()
                ),
                () -> Assertions.assertEquals("Informática", result.getCategory()),
                () -> Assertions.assertEquals(10, result.getQuantityAvailable())
        );
    }

}
