// TODO: Step 5 - Go to lesson.downstream
// Tutorial: TUTORIAL_STEPS.md#step-5-go-to-lessondownstream
package com.tutorial.lesson.downstream.controller

import com.tutorial.lesson.downstream.model.Product
import com.tutorial.lesson.downstream.model.User
import com.tutorial.lesson.downstream.service.DownstreamService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.annotation.*
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

/**
 * REST controller for Lesson 2 - Downstream API Integration.
 * Demonstrates WebClient usage for external API calls with reactive patterns.
 */
@RestController
@RequestMapping("/api/lesson/downstream")
@Tag(
    name = "Lesson 2 - Downstream API Integration",
    description = "Demonstrates reactive external API integration using WebClient. Shows timeout, fallback, and error handling patterns."
)
class DownstreamController(
    private val downstreamService: DownstreamService
) {

    // TODO: Step 5.3.1 - Simple GET Request
    // GET http://localhost:8080/api/lesson/downstream/users
    // TODO: Step 5.3.2 - GET with Path Variable
    // GET http://localhost:8080/api/lesson/downstream/users/1

    @GetMapping("/users/{userId}")
    @Operation(
        summary = "Get user by ID",
        description = "Fetches user information from downstream API by user ID. Demonstrates Mono return type with onErrorResume fallback pattern."
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "User found successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = User::class),
                    examples = [
                        ExampleObject(
                            name = "User Response",
                            value = """{"id":1,"name":"John Doe","email":"john.doe@example.com","phone":"+1-555-0123"}"""
                        )
                    ]
                )]
            ),
            ApiResponse(
                responseCode = "404",
                description = "User not found (returns fallback user)",
                content = [Content()]
            )
        ]
    )
    fun getUserById(
        @Parameter(description = "User ID", example = "1", required = true)
        @PathVariable userId: Long
    ): Mono<ResponseEntity<User>> {
        return downstreamService.getUserInfo(userId)
            .map { ResponseEntity.ok(it) }
            .defaultIfEmpty(ResponseEntity.notFound().build())
    }

    @GetMapping("/users")
    @Operation(
        summary = "Get all users",
        description = "Fetches all users from downstream API. Demonstrates Flux return type for streaming multiple items."
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Users retrieved successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = User::class),
                    examples = [
                        ExampleObject(
                            name = "Users List",
                            value = """[{"id":1,"name":"John Doe","email":"john.doe@example.com","phone":"+1-555-0123"},{"id":2,"name":"Jane Smith","email":"jane.smith@example.com","phone":"+1-555-0124"}]"""
                        )
                    ]
                )]
            )
        ]
    )
    fun getAllUsers(): Flux<User> {
        return downstreamService.getAllUsers()
    }

    @GetMapping("/products/{productId}")
    @Operation(
        summary = "Get product by ID",
        description = "Fetches product information from downstream API by product ID. Demonstrates onErrorResume fallback pattern."
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Product found successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = Product::class),
                    examples = [
                        ExampleObject(
                            name = "Product Response",
                            value = """{"id":101,"name":"Laptop","price":999.99,"description":"High-performance laptop","category":"Electronics"}"""
                        )
                    ]
                )]
            ),
            ApiResponse(
                responseCode = "404",
                description = "Product not found (returns fallback product)",
                content = [Content()]
            )
        ]
    )
    fun getProductById(
        @Parameter(description = "Product ID", example = "101", required = true)
        @PathVariable productId: Long
    ): Mono<ResponseEntity<Product>> {
        return downstreamService.getProductInfo(productId)
            .map { ResponseEntity.ok(it) }
            .defaultIfEmpty(ResponseEntity.notFound().build())
    }

    @GetMapping("/products")
    @Operation(
        summary = "Get all products",
        description = "Fetches all products from downstream API. Returns Flux<Product> for streaming multiple items."
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Products retrieved successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = Product::class),
                    examples = [
                        ExampleObject(
                            name = "Products List",
                            value = """[{"id":101,"name":"Laptop","price":999.99,"description":"High-performance laptop","category":"Electronics"},{"id":102,"name":"Mouse","price":29.99,"description":"Wireless mouse","category":"Electronics"}]"""
                        )
                    ]
                )]
            )
        ]
    )
    fun getAllProducts(): Flux<Product> {
        return downstreamService.getAllProducts()
    }

    @GetMapping("/products/search")
    @Operation(
        summary = "Search products by category",
        description = "Searches products by category from downstream API. Demonstrates query parameter handling with Flux return."
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Search completed successfully",
                content = [Content(
                    mediaType = "application/json",
                    schema = Schema(implementation = Product::class)
                )]
            )
        ]
    )
    fun searchProducts(
        @Parameter(description = "Product category", example = "Electronics", required = true)
        @RequestParam category: String
    ): Flux<Product> {
        return downstreamService.searchProductsByCategory(category)
    }

    @GetMapping("/users/{userId}/enriched")
    // TODO: Step 5.3.3 - Parallel Requests with zip
    // GET http://localhost:8080/api/lesson/downstream/users/1/enriched
    @Operation(
        summary = "Get enriched user data",
        description = """Fetches user information along with their recent products from downstream API.
        |Demonstrates zipWith operator to combine multiple reactive streams into a single result.
        |This pattern is useful when you need to aggregate data from multiple sources."""
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Enriched data retrieved successfully",
                content = [Content(
                    mediaType = "application/json",
                    examples = [
                        ExampleObject(
                            name = "Enriched User Data",
                            value = """{"user":{"id":1,"name":"John Doe","email":"john.doe@example.com","phone":"+1-555-0123"},"recentProducts":[{"id":101,"name":"Laptop","price":999.99,"description":"High-performance laptop","category":"Electronics"}]}"""
                        )
                    ]
                )]
            )
        ]
    )
    fun getEnrichedUserData(
        @Parameter(description = "User ID", example = "1", required = true)
        @PathVariable userId: Long
    ): Mono<ResponseEntity<DownstreamService.EnrichedUserData>> {
        return downstreamService.getEnrichedUserData(userId)
            .map { ResponseEntity.ok(it) }
            .defaultIfEmpty(ResponseEntity.notFound().build())
    }
}
