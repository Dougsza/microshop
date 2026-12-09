package com.doug.microshop.product.api;

import com.doug.microshop.product.api.request.CreateProductRequest;
import com.doug.microshop.product.api.request.UpdateProductRequest;
import com.doug.microshop.product.api.response.ProductResponse;
import com.doug.microshop.product.application.CreateProduct;
import com.doug.microshop.product.application.FindProductById;
import com.doug.microshop.product.application.ListProducts;
import com.doug.microshop.product.application.UpdateProduct;
import com.doug.microshop.product.application.DeleteProduct;
import com.doug.microshop.product.application.pagination.Pagination;
import com.doug.microshop.product.application.query.ProductFilters;
import com.doug.microshop.product.application.pagination.PageResult;
import com.doug.microshop.product.api.response.ProductPageResponse;
import org.springframework.web.bind.annotation.DeleteMapping;
import com.doug.microshop.product.domain.Product;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/api/products")
public class ProductController {

    private final CreateProduct createProduct;
    private final ListProducts listProducts;
    private final FindProductById findProductById;
    private final UpdateProduct updateProduct;
    private final DeleteProduct deleteProduct;

    public ProductController(
            CreateProduct createProduct,
            ListProducts listProducts,
            FindProductById findProductById,
            UpdateProduct updateProduct,
            DeleteProduct deleteProduct
    ) {
        this.createProduct = createProduct;
        this.listProducts = listProducts;
        this.findProductById = findProductById;
        this.updateProduct = updateProduct;
        this.deleteProduct = deleteProduct;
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
    public ProductPageResponse<ProductResponse> list(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "20") int size,
            @RequestParam(defaultValue = "name") String sort,
            @RequestParam(defaultValue = "asc") String direction,
            @RequestParam(required = false) String name,
            @RequestParam(required = false) String category
    ) {
        PageResult<Product> result = listProducts.execute(
                new ProductFilters(name, category),
                new Pagination(page, size, sort, direction)
        );

        List<ProductResponse> content = result.content()
                .stream()
                .map(ProductResponse::from)
                .toList();

        return new ProductPageResponse<>(
                content,
                result.page(),
                result.size(),
                result.totalElements(),
                result.totalPages(),
                result.first(),
                result.last()
        );
    }

    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> findById(
            @PathVariable Long id
    ) {
        Product product = findProductById.execute(id);

        return ResponseEntity.ok(ProductResponse.from(product));
    }

    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(
            @PathVariable Long id,
            @Valid @RequestBody UpdateProductRequest request
    ) {
        Product product = updateProduct.execute(
                id,
                request.name(),
                request.description(),
                request.price(),
                request.category(),
                request.quantityAvailable()
        );

        return ResponseEntity.ok(ProductResponse.from(product));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        deleteProduct.execute(id);

        return ResponseEntity.noContent().build();
    }

}