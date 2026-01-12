package com.tutorial.lesson.sqlite.repository

import com.tutorial.lesson.sqlite.entity.Product
import org.springframework.data.repository.reactive.ReactiveCrudRepository
import org.springframework.stereotype.Repository
import reactor.core.publisher.Flux

/**
 * Reactive repository for Product entity using SQLite R2DBC.
 * Lesson 3: Demonstrates R2DBC (Reactive Relational Database Connectivity) with real SQLite.
 *
 * Key Differences from JDBC:
 * - Non-blocking: All operations return Mono/Flux instead of blocking
 * - Reactive: Supports backpressure and async composition
 * - Same interface: ReactiveCrudRepository mirrors CrudRepository functionality
 */
@Repository
interface ProductRepository : ReactiveCrudRepository<Product, Long> {

    /**
     * Find products by category.
     * Spring Data R2DBC automatically implements this query method.
     */
    fun findByCategory(category: String): Flux<Product>

    /**
     * Find products by stock status.
     */
    fun findByInStock(inStock: Boolean): Flux<Product>

    /**
     * Find products by name containing the search term (case-insensitive).
     * Note: SQLite is case-insensitive by default for LIKE operations.
     */
    fun findByNameContainingIgnoreCase(name: String): Flux<Product>

    /**
     * Find products within a price range.
     */
    fun findByPriceBetween(min: java.math.BigDecimal, max: java.math.BigDecimal): Flux<Product>
}
