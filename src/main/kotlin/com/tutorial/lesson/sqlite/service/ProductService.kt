package com.tutorial.lesson.sqlite.service

import com.tutorial.lesson.sqlite.dto.CreateProductRequest
import com.tutorial.lesson.sqlite.dto.UpdateProductRequest
import com.tutorial.lesson.sqlite.entity.Product
import com.tutorial.lesson.sqlite.repository.ProductRepository
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * Service layer for Product CRUD operations.
 * Lesson 3: Demonstrates reactive service patterns with R2DBC repository.
 *
 * Key Patterns:
 * - Non-blocking database operations via R2DBC
 * - Composable async operations with Mono/Flux
 * - Partial updates using flatMap and copy()
 * - Transaction management (not shown - requires @Transactional)
 */
@Service
class ProductService(private val productRepository: ProductRepository) {

    fun getAllProducts(): Flux<Product> {
        return productRepository.findAll()
    }

    fun getProductById(id: Long): Mono<Product> {
        return productRepository.findById(id)
    }

    fun getProductsByCategory(category: String): Flux<Product> {
        return productRepository.findByCategory(category)
    }

    fun getProductsByStockStatus(inStock: Boolean): Flux<Product> {
        return productRepository.findByInStock(inStock)
    }

    fun searchProductsByName(name: String): Flux<Product> {
        return productRepository.findByNameContainingIgnoreCase(name)
    }

    fun getProductsByPriceRange(min: BigDecimal, max: BigDecimal): Flux<Product> {
        return productRepository.findByPriceBetween(min, max)
    }

    fun createProduct(request: CreateProductRequest): Mono<Product> {
        val product = Product(
            name = request.name,
            description = request.description,
            price = request.price,
            category = request.category,
            inStock = request.inStock,
            createdAt = LocalDateTime.now(),
            updatedAt = LocalDateTime.now()
        )
        return productRepository.save(product)
    }

    fun updateProduct(id: Long, request: UpdateProductRequest): Mono<Product> {
        return productRepository.findById(id)
            .flatMap { existingProduct ->
                val updatedProduct = existingProduct.copy(
                    name = request.name ?: existingProduct.name,
                    description = request.description ?: existingProduct.description,
                    price = request.price ?: existingProduct.price,
                    category = request.category ?: existingProduct.category,
                    inStock = request.inStock ?: existingProduct.inStock,
                    updatedAt = LocalDateTime.now()
                )
                productRepository.save(updatedProduct)
            }
    }

    fun deleteProduct(id: Long): Mono<Void> {
        return productRepository.deleteById(id)
    }

    fun deleteAllProducts(): Mono<Void> {
        return productRepository.deleteAll()
    }
}
