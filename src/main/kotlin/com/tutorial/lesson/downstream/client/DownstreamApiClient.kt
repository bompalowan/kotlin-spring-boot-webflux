package com.tutorial.lesson.downstream.client

import com.tutorial.lesson.downstream.model.Product
import com.tutorial.lesson.downstream.model.User
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import org.springframework.web.reactive.function.client.bodyToMono
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.time.Duration

/**
 * Reactive WebClient for calling downstream APIs.
 * Demonstrates timeout, fallback, and error handling patterns in reactive streams.
 */
@Component
class DownstreamApiClient(
    @Value("\${downstream.api.base-url:http://localhost:8180}")
    private val baseUrl: String,

    @Value("\${downstream.api.timeout:5000}")
    private val timeoutMs: Long
) {
    private val logger = LoggerFactory.getLogger(DownstreamApiClient::class.java)

    private val webClient: WebClient = WebClient.builder()
        .baseUrl(baseUrl)
        .build()

    /**
     * Get user by ID from downstream API.
     * Uses onErrorResume to provide a fallback value when the API fails.
     */
    fun getUserById(userId: Long): Mono<User> {
        logger.info("Fetching user with ID: $userId from downstream API")

        return webClient.get()
            .uri("/api/users/$userId")
            .retrieve()
            .bodyToMono<User>()
            .timeout(Duration.ofMillis(timeoutMs))
            .doOnSuccess { logger.info("Successfully retrieved user: ${it.name}") }
            .doOnError { logger.error("Error fetching user $userId: ${it.message}") }
            .onErrorResume {
                logger.warn("Returning fallback user for ID: $userId")
                Mono.just(User(
                    id = userId,
                    name = "Fallback User",
                    email = "fallback@example.com",
                    phone = null
                ))
            }
    }

    /**
     * Get all users from downstream API.
     * Uses onErrorResume to return an empty Flux when the API fails.
     */
    fun getAllUsers(): Flux<User> {
        logger.info("Fetching all users from downstream API")

        return webClient.get()
            .uri("/api/users")
            .retrieve()
            .bodyToFlux(User::class.java)
            .timeout(Duration.ofMillis(timeoutMs))
            .doOnComplete { logger.info("Successfully retrieved all users") }
            .doOnError { logger.error("Error fetching all users: ${it.message}") }
            .onErrorResume {
                logger.warn("Returning empty list due to error")
                Flux.empty()
            }
    }

    /**
     * Get product by ID from downstream API.
     * Uses onErrorResume to provide a fallback value when the API fails.
     */
    fun getProductById(productId: Long): Mono<Product> {
        logger.info("Fetching product with ID: $productId from downstream API")

        return webClient.get()
            .uri("/api/products/$productId")
            .retrieve()
            .bodyToMono<Product>()
            .timeout(Duration.ofMillis(timeoutMs))
            .doOnSuccess { logger.info("Successfully retrieved product: ${it.name}") }
            .doOnError { logger.error("Error fetching product $productId: ${it.message}") }
            .onErrorResume {
                logger.warn("Returning fallback product for ID: $productId")
                Mono.just(Product(
                    id = productId,
                    name = "Fallback Product",
                    price = 0.0,
                    description = "Product not available",
                    category = "Unknown"
                ))
            }
    }

    /**
     * Get all products from downstream API.
     * Uses onErrorResume to return an empty Flux when the API fails.
     */
    fun getAllProducts(): Flux<Product> {
        logger.info("Fetching all products from downstream API")

        return webClient.get()
            .uri("/api/products")
            .retrieve()
            .bodyToFlux(Product::class.java)
            .timeout(Duration.ofMillis(timeoutMs))
            .doOnComplete { logger.info("Successfully retrieved all products") }
            .doOnError { logger.error("Error fetching all products: ${it.message}") }
            .onErrorResume {
                logger.warn("Returning empty list due to error")
                Flux.empty()
            }
    }

    /**
     * Search products by category.
     * Uses onErrorResume to return an empty Flux when the API fails.
     */
    fun searchProductsByCategory(category: String): Flux<Product> {
        logger.info("Searching products by category: $category")

        return webClient.get()
            .uri("/api/products/search?category=$category")
            .retrieve()
            .bodyToFlux(Product::class.java)
            .timeout(Duration.ofMillis(timeoutMs))
            .doOnComplete { logger.info("Search completed for category: $category") }
            .doOnError { logger.error("Error searching products: ${it.message}") }
            .onErrorResume {
                logger.warn("Returning empty list due to error")
                Flux.empty()
            }
    }
}
