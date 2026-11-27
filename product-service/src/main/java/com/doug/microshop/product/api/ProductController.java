package com.doug.microshop.product.api;

import com.doug.microshop.product.application.CreateProduct;
import com.doug.microshop.product.application.FindProductById;
import com.doug.microshop.product.application.ListProducts;
import com.doug.microshop.product.domain.Product;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import java.util.List;


@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final CreateProduct createProduct;
    private final ListProducts listProducts;
    private final FindProductById findProductById;

    public ProductController(
            CreateProduct createProduct,
            ListProducts listProducts,
            FindProductById findProductById
    ) {
        this.createProduct = createProduct;
        this.listProducts = listProducts;
        this.findProductById = findProductById;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> create(
            @Valid @RequestBody CreateProductRequest request
    ) {
        Product product = createProduct.execute(
                request.name(),
                request.description(),
                request.price(),
                request.category(),
                request.quantityAvailable()
        );

        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(ProductResponse.from(product));
    }

    @GetMapping
    public List<ProductResponse> list() {
        return listProducts.execute()
                .stream()
                .map(ProductResponse::from)
                .toList();
    }
}