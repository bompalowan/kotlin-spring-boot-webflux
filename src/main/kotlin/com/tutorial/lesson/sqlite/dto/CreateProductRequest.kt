package com.tutorial.lesson.sqlite.dto

import io.swagger.v3.oas.annotations.media.Schema
import java.math.BigDecimal

@Schema(
    description = "Request body for creating a new product",
    example = """{"name": "Laptop", "description": "High-performance laptop", "price": 999.99, "category": "Electronics"}"""
)
data class CreateProductRequest(
    @Schema(
        description = "Product name",
        example = "Laptop",
        required = true,
        minLength = 1,
        maxLength = 255
    )
    val name: String,

    @Schema(
        description = "Product description",
        example = "High-performance laptop for gaming"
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
        description = "Initial stock status",
        example = "true",
        defaultValue = "true"
    )
    val inStock: Boolean = true
)
