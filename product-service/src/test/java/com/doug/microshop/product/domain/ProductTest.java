package com.doug.microshop.product.domain;


import java.math.BigDecimal;

import org.junit.jupiter.api.Assertions;
import org.junit.jupiter.api.Test;

class ProductTest {

    @Test
    void createValidProductKeepsCatalogData() {
        Product product = new Product(
                "Notebook",
                "Notebook para trabalho",
                new BigDecimal("3500.00"),
                "Informática",
                10
        );

        Assertions.assertAll(
                () -> Assertions.assertEquals("Notebook", product.getName()),
                () -> Assertions.assertEquals(
                        "Notebook para trabalho",
                        product.getDescription()
                ),
                () -> Assertions.assertEquals(
                        new BigDecimal("3500.00"),
                        product.getPrice()
                ),
                () -> Assertions.assertEquals("Informática", product.getCategory()),
                () -> Assertions.assertEquals(10, product.getQuantityAvailable())
        );
    }

    @Test
    void allowsZeroAvailableQuantity(){
        Product product = new Product(
                "Notebook",
                "Notebook para tranalho",
                new BigDecimal("3500"),
                "Informática",
                0
        );

        Assertions.assertEquals(0, product.getQuantityAvailable());
    }

    @Test
    void rejectsZeroPrice() {
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new Product(
                        "Notebook",
                        "Notebook para trabalho",
                        BigDecimal.ZERO,
                        "Informática",
                        10
                )
        );
    }

    @Test
    void rejectsNegativePrice() {
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new Product(
                        "Notebook",
                        "Notebook para trabalho",
                        new BigDecimal("-1.00"),
                        "Informática",
                        10
                )
        );
    }

    @Test
    void rejectsNegativeAvailableQuantity() {
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new Product(
                        "Notebook",
                        "Notebook para trabalho",
                        new BigDecimal("3500.00"),
                        "Informática",
                        -1
                )
        );
    }
    @Test
    void rejectsNullPrice() {
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new Product(
                        "Notebook",
                        "Notebook para trabalho",
                        null,
                        "Informática",
                        10
                )
        );
    }

    @Test
    void rejectsNullName() {
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new Product(
                        null,
                        "Notebook para trabalho",
                        new BigDecimal("3500.00"),
                        "Informática",
                        10
                )
        );
    }

    @Test
    void rejectsBlankName() {
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new Product(
                        "   ",
                        "Notebook para trabalho",
                        new BigDecimal("3500.00"),
                        "Informática",
                        10
                )
        );
    }

    @Test
    void rejectsNullCategory() {
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new Product(
                        "Notebook",
                        "Notebook para trabalho",
                        new BigDecimal("3500.00"),
                        null,
                        10
                )
        );
    }

    @Test
    void rejectsBlankCategory() {
        Assertions.assertThrows(
                IllegalArgumentException.class,
                () -> new Product(
                        "Notebook",
                        "Notebook para trabalho",
                        new BigDecimal("3500.00"),
                        "   ",
                        10
                )
        );
    }

    @Test
    void allowsMissingDescription() {
        Product product = new Product(
                "Notebook",
                null,
                new BigDecimal("3500.00"),
                "Informática",
                10
        );

        Assertions.assertNull(product.getDescription());
    }

    @Test
    void treatsBlankDescriptionAsMissing() {
        Product product = new Product(
                "Notebook",
                "   ",
                new BigDecimal("3500.00"),
                "Informática",
                10
        );

        Assertions.assertNull(product.getDescription());
    }

    @Test
    void trimsTextFields() {
        Product product = new Product(
                "  Notebook  ",
                "  Notebook para trabalho  ",
                new BigDecimal("3500.00"),
                "  Informática  ",
                10
        );

        Assertions.assertAll(
                () -> Assertions.assertEquals("Notebook", product.getName()),
                () -> Assertions.assertEquals(
                        "Notebook para trabalho",
                        product.getDescription()
                ),
                () -> Assertions.assertEquals(
                        "Informática",
                        product.getCategory()
                )
        );
    }
}
