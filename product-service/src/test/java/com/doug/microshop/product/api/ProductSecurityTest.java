package com.doug.microshop.product.api;

import com.doug.microshop.product.application.CreateProduct;
import com.doug.microshop.product.application.DeleteProduct;
import com.doug.microshop.product.application.FindProductById;
import com.doug.microshop.product.application.ListProducts;
import com.doug.microshop.product.application.pagination.Pagination;
import com.doug.microshop.product.application.query.ProductFilters;
import com.doug.microshop.product.application.pagination.PageResult;
import com.doug.microshop.product.application.UpdateProduct;
import com.doug.microshop.product.domain.Product;
import org.junit.jupiter.api.Test;
import org.mockito.Mockito;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.util.List;

import com.doug.microshop.product.infrastructure.security.SecurityConfig;
import org.springframework.context.annotation.Import;
import org.springframework.test.context.TestPropertySource;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.httpBasic;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(ProductController.class)
@Import(SecurityConfig.class)
@TestPropertySource(properties = {
        "USER_SERVICE_USERNAME=test-user",
        "USER_SERVICE_PASSWORD=test-password"
})
class ProductSecurityTest {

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
    void getProductsWithoutCredentialsReturnsUnauthorized() throws Exception {
        mockMvc.perform(get("/api/products"))
                .andExpect(status().isUnauthorized());
    }

    @Test
    void getProductsWithConfiguredUserReturnsOk() throws Exception {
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
                ));

        mockMvc.perform(get("/api/products")
                        .with(httpBasic("test-user", "test-password")))
                .andExpect(status().isOk());
    }

    @Test
    void postProductAuthenticatedWithCsrfReturnsCreated() throws Exception {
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
                        .with(httpBasic("test-user", "test-password"))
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
                .andExpect(status().isCreated());
    }

    @Test
    void postProductAuthenticatedWithoutCsrfReturnsForbidden() throws Exception {
        mockMvc.perform(post("/api/products")
                        .with(httpBasic("test-user", "test-password"))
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
                .andExpect(status().isForbidden());
    }

    @Test
    void postProductAuthenticatedWithInvalidCsrfReturnsForbidden() throws Exception {
        mockMvc.perform(post("/api/products")
                        .with(httpBasic("test-user", "test-password"))
                        .header("X-CSRF-TOKEN", "invalid-token")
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
                .andExpect(status().isForbidden());
    }
}