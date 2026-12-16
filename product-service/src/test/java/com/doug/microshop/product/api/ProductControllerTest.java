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
import com.doug.microshop.product.application.pagination.PageResult;
import com.doug.microshop.product.application.pagination.Pagination;
import com.doug.microshop.product.application.query.ProductFilters;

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
import com.doug.microshop.product.application.exception.ProductConflictException;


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

        Mockito.when(listProducts.execute(
                        Mockito.any(ProductFilters.class),
                        Mockito.any(Pagination.class)
                ))
                .thenReturn(new PageResult<>(
                        List.of(notebook, mouse),
                        0,
                        20,
                        2,
                        1,
                        true,
                        true
                ))
;

        mockMvc.perform(get("/api/products")
                        .param("page", "0")
                        .param("size", "20")
                        .param("sort", "name")
                        .param("direction", "asc"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Notebook"))
                .andExpect(jsonPath("$.content[0].description").value("Notebook para trabalho"))
                .andExpect(jsonPath("$.content[0].price").value(3500.00))
                .andExpect(jsonPath("$.content[0].category").value("Informática"))
                .andExpect(jsonPath("$.content[0].quantityAvailable").value(10))
                .andExpect(jsonPath("$.content[1].id").value(2))
                .andExpect(jsonPath("$.content[1].name").value("Mouse"))
                .andExpect(jsonPath("$.content[1].description").value("Mouse sem fio"))
                .andExpect(jsonPath("$.content[1].price").value(150.00))
                .andExpect(jsonPath("$.content[1].category").value("Acessórios"))
                .andExpect(jsonPath("$.content[1].quantityAvailable").value(25))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(20))
                .andExpect(jsonPath("$.totalElements").value(2))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    @WithMockUser
    void listsEmptyProductList() throws Exception {
        Mockito.when(listProducts.execute(
                        Mockito.any(ProductFilters.class),
                        Mockito.any(Pagination.class)
                ))
                .thenReturn(new PageResult<>(
                        List.of(),
                        0,
                        20,
                        0,
                        0,
                        true,
                        true
                ))
;

        mockMvc.perform(get("/api/products"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content").isEmpty())
                .andExpect(jsonPath("$.totalElements").value(0));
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
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.error").value("Not Found"))
                .andExpect(jsonPath("$.message").value("Produto não encontrado: 99"))
                .andExpect(jsonPath("$.path").value("/api/products/99"));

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

    @Test
    @WithMockUser
    void listsProductsWithPaginationSortingAndFilters() throws Exception {
        Product notebook = new Product(
                1L,
                "Notebook",
                "Notebook para trabalho",
                new BigDecimal("3500.00"),
                "Informática",
                10
        );

        Mockito.when(listProducts.execute(
                        Mockito.argThat(filters ->
                                "Note".equals(filters.name())
                                        && "Infor".equals(filters.category())
                        ),
                        Mockito.argThat(pagination ->
                                pagination.page() == 0
                                        && pagination.size() == 1
                                        && "name".equals(pagination.sort())
                                        && "asc".equals(pagination.direction())
                        )
                ))
                .thenReturn(new PageResult<>(
                        List.of(notebook),
                        0,
                        1,
                        1,
                        1,
                        true,
                        true
                ))
;

        mockMvc.perform(get("/api/products")
                        .param("page", "0")
                        .param("size", "1")
                        .param("sort", "name")
                        .param("direction", "asc")
                        .param("name", "Note")
                        .param("category", "Infor"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content[0].id").value(1))
                .andExpect(jsonPath("$.content[0].name").value("Notebook"))
                .andExpect(jsonPath("$.page").value(0))
                .andExpect(jsonPath("$.size").value(1))
                .andExpect(jsonPath("$.totalElements").value(1))
                .andExpect(jsonPath("$.totalPages").value(1));
    }

    @Test
    @WithMockUser
    void rejectsInvalidPaginationParameters() throws Exception {
        mockMvc.perform(get("/api/products")
                        .param("page", "-1")
                        .param("size", "20"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Página não pode ser negativa."));

        mockMvc.perform(get("/api/products")
                        .param("page", "0")
                        .param("sort", "unknown"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message")
                        .value("Campo de ordenação inválido: unknown"));
    }

    @Test
    @WithMockUser
    void returnsConflictWhenProductNameAlreadyExists() throws Exception {
        Mockito.when(createProduct.execute(
                "Notebook",
                "Notebook para trabalho",
                new BigDecimal("3500.00"),
                "Informática",
                10
        )).thenThrow(
                new ProductConflictException("Notebook")
        );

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
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message")
                        .value("Já existe um produto com o nome: Notebook"))
                .andExpect(jsonPath("$.path").value("/api/products"));
    }

    @Test
    @WithMockUser
    void returnsBadRequestWithStandardErrorResponseWhenRequestIsInvalid()
            throws Exception {
        mockMvc.perform(post("/api/products")
                        .with(csrf())
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("""
                        {
                          "name": "",
                          "description": "Descrição",
                          "price": 0,
                          "category": "",
                          "quantityAvailable": -1
                        }
                        """))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.status").value(400))
                .andExpect(jsonPath("$.error").value("Bad Request"))
                .andExpect(jsonPath("$.message").exists())
                .andExpect(jsonPath("$.path").value("/api/products"));
    }

    @Test
    @WithMockUser
    void returnsConflictWhenUpdatingProductToAnExistingName() throws Exception {
        Mockito.when(updateProduct.execute(
                1L,
                "Notebook",
                "Descrição",
                new BigDecimal("3500.00"),
                "Informática",
                10
        )).thenThrow(new ProductConflictException("Notebook"));

        mockMvc.perform(put("/api/products/1")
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
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.status").value(409))
                .andExpect(jsonPath("$.error").value("Conflict"))
                .andExpect(jsonPath("$.message")
                        .value("Já existe um produto com o nome: Notebook"))
                .andExpect(jsonPath("$.path").value("/api/products/1"));
    }
}