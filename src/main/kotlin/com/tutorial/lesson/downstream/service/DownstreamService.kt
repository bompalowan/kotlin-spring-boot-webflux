package com.tutorial.lesson.downstream.service

import com.tutorial.lesson.downstream.client.DownstreamApiClient
import com.tutorial.lesson.downstream.model.Product
import com.tutorial.lesson.downstream.model.User
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono

/**
 * Service layer for downstream API integration.
 * Demonstrates reactive composition patterns like zipWith for combining multiple streams.
 */
@Service
class DownstreamService(
    private val downstreamApiClient: DownstreamApiClient
) {
    private val logger = LoggerFactory.getLogger(DownstreamService::class.java)

    /**
     * Get user information by ID
     */
    fun getUserInfo(userId: Long): Mono<User> {
        logger.info("Service: Getting user info for ID: $userId")
        return downstreamApiClient.getUserById(userId)
    }

    /**
     * Get all users
     */
    fun getAllUsers(): Flux<User> {
        logger.info("Service: Getting all users")
        return downstreamApiClient.getAllUsers()
    }

    /**
     * Get product information by ID
     */
    fun getProductInfo(productId: Long): Mono<Product> {
        logger.info("Service: Getting product info for ID: $productId")
        return downstreamApiClient.getProductById(productId)
    }

    /**
     * Get all products
     */
    fun getAllProducts(): Flux<Product> {
        logger.info("Service: Getting all products")
        return downstreamApiClient.getAllProducts()
    }

    /**
     * Search products by category
     */
    fun searchProductsByCategory(category: String): Flux<Product> {
        logger.info("Service: Searching products by category: $category")
        return downstreamApiClient.searchProductsByCategory(category)
    }

    /**
     * Get enriched user data (combining user with their recent products).
     * Demonstrates using zipWith to combine a Mono and a Flux into a single result.
     *
     * Reactive pattern: zipWith combines two streams and emits a tuple when both have values.
     * This is useful for aggregating data from multiple sources.
     */
    fun getEnrichedUserData(userId: Long): Mono<EnrichedUserData> {
        logger.info("Service: Getting enriched data for user: $userId")

        val userMono = downstreamApiClient.getUserById(userId)
        val productsFlux = downstreamApiClient.getAllProducts().take(3) // Sample: get first 3 products

        return userMono.zipWith(productsFlux.collectList())
            .map { tuple ->
                EnrichedUserData(
                    user = tuple.t1,
                    recentProducts = tuple.t2
                )
            }
    }

    data class EnrichedUserData(
        val user: User,
        val recentProducts: List<Product>
    )
}
