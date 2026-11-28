package com.doug.microshop.product.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import com.doug.microshop.product.application.DeleteProduct;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;

import com.doug.microshop.product.application.*;
import org.springframework.security.test.context.support.WithMockUser;
import com.doug.microshop.product.application.exception.ProductNotFoundException;

import java.math.BigDecimal;
import java.util.List;

import com.doug.microshop.product.domain.Product;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;


@WebMvcTest(ProductController.class)
public class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private CreateProduct createProduct;

    @MockitoBean
    private ListProducts listProducts;

    @MockitoBean
    private FindProductById findProductById;

    @MockitoBean
    private UpdateProduct updateProduct;

    @MockitoBean
    private DeleteProduct deleteProduct;

    @Test
    @WithMockUser
    void createsProduct() throws Exception {
        Product product = new Product(
                1L,
                "Notebook",
                "Notebook para trabalho",
                new BigDecimal("3500.00"),
                "Informática",
                10
        );

        Mockito.when(createProduct.execute(
                "Notebook",
                "Notebook para trabalho",
                new BigDecimal("3500.00"),
                "Informática",
                10
        )).thenReturn(product);

        mockMvc.perform(post("/api/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "name": "Notebook",
                          "description": "Notebook para trabalho",
                          "price": 3500.00,
                          "category": "Informática",
                          "quantityAvailable": 10
                        }
                        """))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Notebook"))
                .andExpect(jsonPath("$.description").value("Notebook para trabalho"))
                .andExpect(jsonPath("$.price").value(3500.00))
                .andExpect(jsonPath("$.category").value("Informática"))
                .andExpect(jsonPath("$.quantityAvailable").value(10));
    }

    @Test
    @WithMockUser
    void listsProducts() throws Exception {
        Product notebook = new Product(
                1L,
                "Notebook",
                "Notebook para trabalho",
                new BigDecimal("3500.00"),
                "Informática",
                10
        );

        Product mouse = new Product(
                2L,
                "Mouse",
                "Mouse sem fio",
                new BigDecimal("150.00"),
                "Acessórios",
                25
        );

        Mockito.when(listProducts.execute()).thenReturn(List.of(notebook, mouse));

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(1))
                .andExpect(jsonPath("$[0].name").value("Notebook"))
                .andExpect(jsonPath("$[0].description").value("Notebook para trabalho"))
                .andExpect(jsonPath("$[0].price").value(3500.00))
                .andExpect(jsonPath("$[0].category").value("Informática"))
                .andExpect(jsonPath("$[0].quantityAvailable").value(10))
                .andExpect(jsonPath("$[1].id").value(2))
                .andExpect(jsonPath("$[1].name").value("Mouse"));
    }

    @Test
    @WithMockUser
    void listsEmptyProductList() throws Exception {
        Mockito.when(listProducts.execute()).thenReturn(List.of());

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$").isEmpty());
    }

    @Test
    @WithMockUser
    void findsProductById() throws Exception {
        Product product = new Product(
                1L,
                "Notebook",
                "Notebook para trabalho",
                new BigDecimal("3500.00"),
                "Informática",
                10
        );

        Mockito.when(findProductById.execute(1L))
                .thenReturn(product);

        mockMvc.perform(get("/api/products/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Notebook"))
                .andExpect(jsonPath("$.category").value("Informática"));
    }

    @Test
    @WithMockUser
    void updatesProduct() throws Exception {
        Product updatedProduct = new Product(
                1L,
                "Notebook atualizado",
                "Descrição atualizada",
                new BigDecimal("3500.00"),
                "Informática",
                10
        );

        Mockito.when(updateProduct.execute(
                1L,
                "Notebook atualizado",
                "Descrição atualizada",
                new BigDecimal("3500.00"),
                "Informática",
                10
        )).thenReturn(updatedProduct);

        mockMvc.perform(put("/api/products/1")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "Notebook atualizado",
                              "description": "Descrição atualizada",
                              "price": 3500.00,
                              "category": "Informática",
                              "quantityAvailable": 10
                            }
                            """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(1))
                .andExpect(jsonPath("$.name").value("Notebook atualizado"))
                .andExpect(jsonPath("$.description").value("Descrição atualizada"))
                .andExpect(jsonPath("$.price").value(3500.00))
                .andExpect(jsonPath("$.category").value("Informática"))
                .andExpect(jsonPath("$.quantityAvailable").value(10));
    }

    @Test
    @WithMockUser
    void returnsNotFoundWhenProductDoesNotExist() throws Exception {
        Mockito.when(findProductById.execute(99L))
                .thenThrow(new ProductNotFoundException(99L));

        mockMvc.perform(get("/api/products/99"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Produto não encontrado: 99"));
    }

    @Test
    @WithMockUser
    void returnsNotFoundWhenUpdatingInexistentProduct() throws Exception {
        Mockito.when(updateProduct.execute(
                Mockito.eq(99L),
                Mockito.anyString(),
                Mockito.nullable(String.class),
                Mockito.any(),
                Mockito.anyString(),
                Mockito.anyInt()
        )).thenThrow(new ProductNotFoundException(99L));

        mockMvc.perform(put("/api/products/99")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                            {
                              "name": "Notebook",
                              "description": "Descrição",
                              "price": 3500.00,
                              "category": "Informática",
                              "quantityAvailable": 10
                            }
                            """))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Produto não encontrado: 99"));
    }

    @Test
    @WithMockUser
    void deletesProduct() throws Exception {
        mockMvc.perform(delete("/api/products/1")
                        .with(csrf()))
                .andExpect(status().isNoContent());

        Mockito.verify(deleteProduct).execute(1L);
    }

    @Test
    @WithMockUser
    void returnsNotFoundWhenDeletingInexistentProduct() throws Exception {
        Mockito.doThrow(new ProductNotFoundException(99L))
                .when(deleteProduct).execute(99L);

        mockMvc.perform(delete("/api/products/99")
                        .with(csrf()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.message")
                        .value("Produto não encontrado: 99"));
    }
}
