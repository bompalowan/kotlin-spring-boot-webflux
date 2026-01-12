package com.tutorial.lesson.downstream.model

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "User information from downstream API")
data class User(
    @Schema(description = "User ID", example = "1")
    val id: Long,

    @Schema(description = "User name", example = "John Doe")
    val name: String,

    @Schema(description = "User email", example = "john.doe@example.com")
    val email: String,

    @Schema(description = "User phone", example = "+1-555-0123")
    val phone: String? = null
)

@Schema(description = "Product information from downstream API")
data class Product(
    @Schema(description = "Product ID", example = "101")
    val id: Long,

    @Schema(description = "Product name", example = "Laptop")
    val name: String,

    @Schema(description = "Product price", example = "999.99")
    val price: Double,

    @Schema(description = "Product description", example = "High-performance laptop")
    val description: String? = null,

    @Schema(description = "Product category", example = "Electronics")
    val category: String? = null
)

@Schema(description = "API response wrapper")
data class ApiResponse<T>(
    @Schema(description = "Response status", example = "success")
    val status: String,

    @Schema(description = "Response data")
    val data: T,

    @Schema(description = "Response message", example = "Data retrieved successfully")
    val message: String? = null
)
