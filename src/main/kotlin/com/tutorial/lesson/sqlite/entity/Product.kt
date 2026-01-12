package com.tutorial.lesson.sqlite.entity

import io.swagger.v3.oas.annotations.media.Schema
import org.springframework.data.annotation.Id
import org.springframework.data.relational.core.mapping.Table
import java.math.BigDecimal
import java.time.LocalDateTime

/**
 * Product entity for SQLite R2DBC demonstration.
 * Lesson 3: Working with real SQLite database using reactive R2DBC drivers.
 */
@Table("products")
@Schema(
    description = "Product entity for SQLite database demonstration",
    example = """{"id": 1, "name": "Laptop", "description": "High-performance laptop", "price": 999.99, "category": "Electronics", "inStock": true}"""
)
data class Product(
    @Id
    @Schema(
        description = "Unique identifier (auto-incremented by SQLite)",
        example = "1",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    val id: Long? = null,

    @Schema(
        description = "Product name",
        example = "Laptop",
        required = true
    )
    val name: String,

    @Schema(
        description = "Product description",
        example = "High-performance laptop for gaming and productivity"
    )
    val description: String? = null,

    @Schema(
        description = "Product price",
        example = "999.99",
        required = true
    )
    val price: BigDecimal,

    @Schema(
        description = "Product category",
        example = "Electronics"
    )
    val category: String? = null,

    @Schema(
        description = "Whether the product is in stock",
        example = "true",
        defaultValue = "true"
    )
    val inStock: Boolean = true,

    @Schema(
        description = "Creation timestamp",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    val createdAt: LocalDateTime = LocalDateTime.now(),

    @Schema(
        description = "Last update timestamp",
        accessMode = Schema.AccessMode.READ_ONLY
    )
    val updatedAt: LocalDateTime = LocalDateTime.now()
)
