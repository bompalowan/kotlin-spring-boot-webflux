// TODO: Step 6 - Go to lesson.sqlite (R2DBC)
// Tutorial: TUTORIAL_STEPS.md#step-6-go-to-lesssqlite-r2dbc
package com.tutorial.lesson.sqlite.controller

import com.tutorial.lesson.sqlite.dto.CreateProductRequest
import com.tutorial.lesson.sqlite.dto.UpdateProductRequest
import com.tutorial.lesson.sqlite.entity.Product
import com.tutorial.lesson.sqlite.service.ProductService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.math.BigDecimal

/**
 * REST controller for Lesson 3 - SQLite with R2DBC.
 * Demonstrates reactive database operations using SQLite with R2DBC driver.
 *
 * Key Learning Points:
 * - R2DBC provides non-blocking database access (unlike JDBC)
 * - Same reactive patterns as CRUD lesson (Mono/Flux return types)
 * - Real SQLite database with file persistence
 * - Connection pooling for efficient database connections
 */
@RestController
@RequestMapping("/api/lesson/sqlite/products")
@Tag(
    name = "Lesson 3 - SQLite with R2DBC",
    description = """Reactive database operations using SQLite with R2DBC driver.
    |R2DBC (Reactive Relational Database Connectivity) provides non-blocking database access.
    |Demonstrates CRUD operations, custom queries, and connection configuration."""
)
class ProductController(private val productService: ProductService) {

    // TODO: Step 6.2.1 - Create a Product
    // POST http://localhost:8080/api/lesson/sqlite/products
    // TODO: Step 6.2.2 - Get All Products
    // GET http://localhost:8080/api/lesson/sqlite/products

    @GetMapping
    @Operation(
        summary = "Get all products",
        description = """Retrieve all products from the SQLite database.
        |Returns Flux<Product> for streaming multiple items.
        |This demonstrates the non-blocking nature of R2DBC - data streams as it's fetched."""
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Products retrieved successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = Product::class)
                )]
            )
        ]
    )
    fun getAllProducts(): Flux<Product> {
        return productService.getAllProducts()
    }

    @GetMapping("/{id}")
    @Operation(
        summary = "Get product by ID",
        description = """Retrieve a specific product by ID.
        |Returns Mono<Product> for a single async result.
        |Uses findById() which returns empty Mono if not found."""
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Product found",
                content = [Content(mediaType = "application/json", schema = Schema(implementation = Product::class))]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Product not found"
            )
        ]
    )
    fun getProductById(
        @Parameter(description = "Product ID", example = "1")
        @PathVariable id: Long
    ): Mono<ResponseEntity<Product>> {
        return productService.getProductById(id)
            .map { ResponseEntity.ok(it) }
            .defaultIfEmpty(ResponseEntity.notFound().build())
    }

    @GetMapping("/category/{category}")
    @Operation(
        summary = "Get products by category",
        description = """Find all products in a specific category.
        |Demonstrates custom query method in repository: findByCategory().
        |Returns Flux<Product> since multiple products can match."""
    )
    fun getProductsByCategory(
        @Parameter(description = "Product category", example = "Electronics")
        @PathVariable category: String
    ): Flux<Product> {
        return productService.getProductsByCategory(category)
    }

    @GetMapping("/search")
    @Operation(
        summary = "Search products by name",
        description = """Search for products with name containing the search term.
        |Demonstrates case-insensitive search with LIKE operator.
        |Query method: findByNameContainingIgnoreCase()."""
    )
    fun searchProducts(
        @Parameter(description = "Search term", example = "laptop")
        @RequestParam name: String
    ): Flux<Product> {
        return productService.searchProductsByName(name)
    }

    @GetMapping("/price-range")
    @Operation(
        summary = "Get products by price range",
        description = """Find products within a specified price range.
        |Demonstrates range query: findByPriceBetween(min, max).
        |Useful for filtering products by price."""
    )
    fun getProductsByPriceRange(
        @Parameter(description = "Minimum price", example = "100")
        @RequestParam min: BigDecimal,
        @Parameter(description = "Maximum price", example = "1000")
        @RequestParam max: BigDecimal
    ): Flux<Product> {
        return productService.getProductsByPriceRange(min, max)
    }

    @GetMapping("/in-stock")
    @Operation(
        summary = "Get products by stock status",
        description = """Find products by their stock availability.
        |Demonstrates boolean query: findByInStock().
        |Returns only products that are in stock."""
    )
    fun getProductsInStock(
        @Parameter(description = "Stock status", example = "true")
        @RequestParam(defaultValue = "true") inStock: Boolean
    ): Flux<Product> {
        return productService.getProductsByStockStatus(inStock)
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    @Operation(
        summary = "Create a new product",
        description = """Create a new product in the SQLite database.
        |Demonstrates insert operation with R2DBC.
        |The ID is auto-generated by SQLite."""
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "201",
                description = "Product created successfully",
                content = [Content(mediaType = "application/json", schema = Schema(implementation = Product::class))]
            )
        ]
    )
    fun createProduct(@RequestBody request: CreateProductRequest): Mono<Product> {
        return productService.createProduct(request)
    }

    @PutMapping("/{id}")
    @Operation(
        summary = "Update a product",
        description = """Update an existing product's fields.
        |Uses flatMap to chain findById and save operations.
        |Demonstrates partial updates - only provided fields are updated."""
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Product updated",
                content = [Content(mediaType = "application/json", schema = Schema(implementation = Product::class))]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Product not found"
            )
        ]
    )
    fun updateProduct(
        @Parameter(description = "Product ID", example = "1")
        @PathVariable id: Long,
        @RequestBody request: UpdateProductRequest
    ): Mono<ResponseEntity<Product>> {
        return productService.updateProduct(id, request)
            .map { ResponseEntity.ok(it) }
            .defaultIfEmpty(ResponseEntity.notFound().build())
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
        summary = "Delete a product",
        description = """Delete a product by ID.
        |Returns Mono<Void> which completes when deletion is done.
        |No response body is returned."""
    )
    @ApiResponses(
        value = [
            ApiResponse(responseCode = "204", description = "Product deleted"),
            ApiResponse(responseCode = "404", description = "Product not found")
        ]
    )
    fun deleteProduct(
        @Parameter(description = "Product ID", example = "1")
        @PathVariable id: Long
    ): Mono<Void> {
        return productService.deleteProduct(id)
    }

    @DeleteMapping
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(
        summary = "Delete all products",
        description = """Delete all products from the database.
        |Use with caution! This operation cannot be undone.
        |Demonstrates deleteAll() repository method."""
    )
    fun deleteAllProducts(): Mono<Void> {
        return productService.deleteAllProducts()
    }
}
