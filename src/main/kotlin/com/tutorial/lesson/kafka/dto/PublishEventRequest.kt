package com.tutorial.lesson.kafka.dto

import io.swagger.v3.oas.annotations.media.Schema

/**
 * Request DTO for publishing Kafka events via REST API.
 * Lesson 4: Demonstrates bridging REST and Kafka with reactive streams.
 */

@Schema(description = "Request to publish a task event to Kafka")
data class PublishTaskEventRequest(
    @Schema(description = "Event type", example = "CREATED", required = true)
    val eventType: String,

    @Schema(description = "Task ID", example = "123", required = true)
    val taskId: Long,

    @Schema(description = "Task title", example = "Buy groceries", required = true)
    val title: String,

    @Schema(description = "Task description", example = "Milk, eggs, bread")
    val description: String? = null,

    @Schema(description = "Completion status", example = "false")
    val completed: Boolean = false,

    @Schema(description = "User who triggered the event", example = "john.doe")
    val userId: String? = null
)

@Schema(description = "Request to publish an order event to Kafka")
data class PublishOrderEventRequest(
    @Schema(description = "Event type", example = "ORDER_PLACED", required = true)
    val eventType: String,

    @Schema(description = "Order ID", example = "ORD-12345", required = true)
    val orderId: String,

    @Schema(description = "Customer ID", example = "CUST-001", required = true)
    val customerId: String,

    @Schema(description = "Product IDs in the order", example = "[\"PROD-1\", \"PROD-2\"]", required = true)
    val productIds: List<String>,

    @Schema(description = "Total order amount", example = "299.99", required = true)
    val totalAmount: Double,

    @Schema(description = "Payment method", example = "CREDIT_CARD", required = true)
    val paymentMethod: String
)
