package com.tutorial.lesson.kafka.model

import io.swagger.v3.oas.annotations.media.Schema
import java.time.LocalDateTime

/**
 * Kafka event models for Lesson 4.
 * Demonstrates reactive Kafka integration with Spring Boot and Reactor Kafka.
 */

/**
 * Task event for demonstrating task-related Kafka operations.
 * This event represents changes to task state (created, updated, deleted).
 */
@Schema(description = "Task event for Kafka messaging")
data class TaskEvent(
    @Schema(description = "Event type (CREATED, UPDATED, DELETED)", example = "CREATED")
    val eventType: String,

    @Schema(description = "Task ID", example = "123")
    val taskId: Long,

    @Schema(description = "Task title", example = "Buy groceries")
    val title: String,

    @Schema(description = "Task description", example = "Milk, eggs, bread")
    val description: String? = null,

    @Schema(description = "Completion status", example = "false")
    val completed: Boolean = false,

    @Schema(description = "Event timestamp", example = "2026-01-10T10:30:00")
    val timestamp: LocalDateTime = LocalDateTime.now(),

    @Schema(description = "User who triggered the event", example = "john.doe")
    val userId: String? = null
)

/**
 * Order event for demonstrating order processing with Kafka.
 * This represents an e-commerce order being placed, processed, or shipped.
 */
@Schema(description = "Order event for Kafka messaging")
data class OrderEvent(
    @Schema(description = "Event type", example = "ORDER_PLACED")
    val eventType: String,

    @Schema(description = "Order ID", example = "ORD-12345")
    val orderId: String,

    @Schema(description = "Customer ID", example = "CUST-001")
    val customerId: String,

    @Schema(description = "Product IDs in the order", example = "[\"PROD-1\", \"PROD-2\"]")
    val productIds: List<String>,

    @Schema(description = "Total order amount", example = "299.99")
    val totalAmount: Double,

    @Schema(description = "Payment method", example = "CREDIT_CARD")
    val paymentMethod: String,

    @Schema(description = "Event timestamp", example = "2026-01-10T14:30:00")
    val timestamp: LocalDateTime = LocalDateTime.now()
)

/**
 * Message acknowledging Kafka event consumption.
 * Returned by the consumer to confirm events are being processed.
 */
@Schema(description = "Acknowledgment message for consumed events")
data class ConsumerAck(
    @Schema(description = "Acknowledgment message", example = "Event processed successfully")
    val message: String,

    @Schema(description = "Topic the event was consumed from", example = "task-events")
    val topic: String,

    @Schema(description = "Partition ID", example = "0")
    val partition: Int,

    @Schema(description = "Offset of the consumed message", example = "42")
    val offset: Long,

    @Schema(description = "Processing timestamp", example = "2026-01-10T10:30:05")
    val processedAt: LocalDateTime = LocalDateTime.now()
)
