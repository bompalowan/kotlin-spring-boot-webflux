package com.tutorial.lesson.sqlite.dto

import io.swagger.v3.oas.annotations.media.Schema
import java.math.BigDecimal

@Schema(
    description = "Request body for updating an existing product. All fields are optional.",
    example = """{"name": "Gaming Laptop", "price": 1099.99, "inStock": false}"""
)
data class UpdateProductRequest(
    @Schema(
        description = "Updated product name",
        example = "Gaming Laptop",
        required = false
    )
    val name: String? = null,

    @Schema(
        description = "Updated product description",
        example = "High-end gaming laptop with RTX graphics"
    )
    val description: String? = null,

    @Schema(
        description = "Updated product price",
        example = "1099.99"
    )
    val price: BigDecimal? = null,

    @Schema(
        description = "Updated product category",
        example = "Gaming"
    )
    val category: String? = null,

    @Schema(
        description = "Updated stock status",
        example = "false"
    )
    val inStock: Boolean? = null
)
