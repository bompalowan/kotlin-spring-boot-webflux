// TODO: Step 11 - Go to lesson.kafka
// Tutorial: TUTORIAL_STEPS.md#step-11-go-to-lessonkafka
package com.tutorial.lesson.kafka.controller

import com.tutorial.lesson.kafka.consumer.KafkaConsumerService
import com.tutorial.lesson.kafka.dto.PublishOrderEventRequest
import com.tutorial.lesson.kafka.dto.PublishTaskEventRequest
import com.tutorial.lesson.kafka.model.OrderEvent
import com.tutorial.lesson.kafka.model.TaskEvent
import com.tutorial.lesson.kafka.producer.KafkaProducerService
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.ExampleObject
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.http.codec.ServerSentEvent
import org.springframework.web.bind.annotation.*
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import java.time.Duration
import java.time.LocalDateTime

/**
 * REST controller for Lesson 4 - Kafka Integration.
 * Demonstrates reactive Kafka producer and consumer patterns.
 *
 * Key Learning Points:
 * - Non-blocking event publishing with KafkaSender
 * - Streaming event consumption with Server-Sent Events (SSE)
 * - Manual offset acknowledgment for reliability
 * - Backpressure in Kafka consumers
 */
@RestController
@RequestMapping("/api/lesson/kafka")
@Tag(
    name = "Lesson 4 - Kafka Integration",
    description = """Reactive Kafka integration using Reactor Kafka.
    |Demonstrates non-blocking event publishing and streaming consumption.
    |Key concepts: Producer (Sender), Consumer (Receiver), Offset Management, Backpressure."""
)
class KafkaController(
    private val producerService: KafkaProducerService,
    private val consumerService: KafkaConsumerService
) {

    // ========== Producer Endpoints ==========
    // TODO: Step 11.4.1 - Publish Task Event
    // POST http://localhost:8080/api/lesson/kafka/publish/task
    // TODO: Step 11.4.2 - Publish Order Event
    // POST http://localhost:8080/api/lesson/kafka/publish/order

    @PostMapping("/publish/task")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(
        summary = "Publish a task event to Kafka",
        description = """Publishes a task event (created, updated, deleted) to the task-events topic.
        |Returns immediately after sending (non-blocking).
        |The actual send completes asynchronously."""
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "202",
                description = "Event accepted for publishing"
            ),
            ApiResponse(
                responseCode = "500",
                description = "Failed to publish event"
            )
        ]
    )
    fun publishTaskEvent(@RequestBody request: PublishTaskEventRequest): Mono<Map<String, Any>> {
        val event = TaskEvent(
            eventType = request.eventType,
            taskId = request.taskId,
            title = request.title,
            description = request.description,
            completed = request.completed,
            userId = request.userId
        )

        return producerService.sendTaskEvent(event)
            .map { result ->
                val metadata = result.recordMetadata()
                mapOf(
                    "status" to "published",
                    "correlationId" to result.correlationMetadata(),
                    "topic" to metadata.topic(),
                    "partition" to metadata.partition(),
                    "offset" to metadata.offset(),
                    "timestamp" to metadata.timestamp()
                )
            }
            .map { response -> response + ("message" to "Task event published successfully") }
    }

    @PostMapping("/publish/order")
    @ResponseStatus(HttpStatus.ACCEPTED)
    @Operation(
        summary = "Publish an order event to Kafka",
        description = """Publishes an order event to the order-events topic.
        |Same pattern as task events but for a different topic."""
    )
    fun publishOrderEvent(@RequestBody request: PublishOrderEventRequest): Mono<Map<String, Any>> {
        val event = OrderEvent(
            eventType = request.eventType,
            orderId = request.orderId,
            customerId = request.customerId,
            productIds = request.productIds,
            totalAmount = request.totalAmount,
            paymentMethod = request.paymentMethod
        )

        return producerService.sendOrderEvent(event)
            .map { result ->
                val metadata = result.recordMetadata()
                mapOf(
                    "status" to "published",
                    "correlationId" to result.correlationMetadata(),
                    "topic" to metadata.topic(),
                    "partition" to metadata.partition(),
                    "offset" to metadata.offset(),
                    "timestamp" to metadata.timestamp()
                )
            }
    }

    @PostMapping("/publish/batch/tasks")
    @ResponseStatus(HttpStatus.ACCEPTED)
    // TODO: Step 11.4.3 - Publish Batch Events
    // POST http://localhost:8080/api/lesson/kafka/publish/batch/tasks
    @Operation(
        summary = "Publish multiple task events in batch",
        description = """Demonstrates batch publishing for efficiency.
        |Sends multiple events in a single operation.
        |Useful for bulk operations or catching up on missed events."""
    )
    fun publishBatchTaskEvents(@RequestBody events: List<PublishTaskEventRequest>): Mono<Map<String, Any>> {
        val taskEvents = events.map { request ->
            TaskEvent(
                eventType = request.eventType,
                taskId = request.taskId,
                title = request.title,
                description = request.description,
                completed = request.completed,
                userId = request.userId
            )
        }

        return producerService.sendBatchTaskEvents(taskEvents)
            .map { results ->
                val successful = results.count { it.exception() == null }
                mapOf(
                    "status" to "batch_published",
                    "total" to results.size,
                    "successful" to successful,
                    "failed" to (results.size - successful)
                )
            }
    }

    // ========== Consumer Endpoints ==========

    @GetMapping("/consume/tasks", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    @Operation(
        summary = "Stream task events from Kafka",
        description = """Consumes task events from Kafka and streams them via Server-Sent Events (SSE).
        |Returns a continuous stream of events as they arrive.
        |Use curl or SSE client to test:
        |curl -N http://localhost:8080/api/lesson/kafka/consume/tasks"""
    )
    @ApiResponses(
        value = [
            ApiResponse(
                responseCode = "200",
                description = "Streaming task events",
                content = [Content(
                    mediaType = "text/event-stream",
                    schema = Schema(implementation = String::class)
                )]
            )
        ]
    )
    fun consumeTaskEvents(): Flux<ServerSentEvent<String>> {
        return consumerService.consumeTaskEvents()
            .map { ack ->
                ServerSentEvent.builder<String>()
                    .id("${ack.topic}-${ack.partition}-${ack.offset}")
                    .event("task-event")
                    .data(ack.message)
                    .build()
            }
            .doOnSubscribe { println("[API] Client subscribed to task events") }
            .doOnCancel { println("[API] Client unsubscribed from task events") }
    }

    @GetMapping("/consume/orders", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    @Operation(
        summary = "Stream order events from Kafka",
        description = """Consumes order events from Kafka and streams them via SSE.
        |Same pattern as task events but for the order topic."""
    )
    fun consumeOrderEvents(): Flux<ServerSentEvent<String>> {
        return consumerService.consumeOrderEvents()
            .map { ack ->
                ServerSentEvent.builder<String>()
                    .id("${ack.topic}-${ack.partition}-${ack.offset}")
                    .event("order-event")
                    .data(ack.message)
                    .build()
            }
    }

    @GetMapping("/consume/all", produces = [MediaType.TEXT_EVENT_STREAM_VALUE])
    @Operation(
        summary = "Stream all events from Kafka",
        description = """Consumes events from all topics and streams them via SSE.
        |Demonstrates handling multiple event types in a single consumer."""
    )
    fun consumeAllEvents(): Flux<ServerSentEvent<Map<String, Any>>> {
        return consumerService.consumeAllEvents()
            .map { ack ->
                ServerSentEvent.builder<Map<String, Any>>()
                    .id("${ack.topic}-${ack.partition}-${ack.offset}")
                    .event("kafka-event")
                    .data(mapOf(
                        "message" to ack.message,
                        "topic" to ack.topic,
                        "partition" to ack.partition,
                        "offset" to ack.offset,
                        "processedAt" to ack.processedAt.toString()
                    ))
                    .build()
            }
    }

    // ========== Status/Info Endpoints ==========

    @GetMapping("/topics")
    @Operation(
        summary = "Get Kafka topic information",
        description = """Returns information about the configured Kafka topics.
        |Useful for verifying topic configuration."""
    )
    fun getTopics(): Mono<Map<String, Any>> {
        return Mono.just(mapOf(
            "topics" to listOf(
                mapOf("name" to "task-events", "purpose" to "Task state changes"),
                mapOf("name" to "order-events", "purpose" to "Order processing")
            ),
            "bootstrapServers" to "localhost:9092",
            "consumerGroup" to "reactive-tutorial-group"
        ))
    }

    @GetMapping("/info")
    @Operation(
        summary = "Get Kafka lesson information",
        description = """Returns information about this Kafka lesson.
        |Explains key concepts and patterns demonstrated."""
    )
    fun getInfo(): Mono<Map<String, Any>> {
        return Mono.just(mapOf(
            "lesson" to "Reactive Kafka Integration",
            "concepts" to listOf(
                "KafkaSender: Non-blocking event publishing",
                "KafkaReceiver: Non-blocking event consumption",
                "Manual offset acknowledgment",
                "Backpressure support",
                "Server-Sent Events (SSE) for streaming"
            ),
            "topics" to mapOf(
                "task-events" to "Task state change events (created, updated, deleted)",
                "order-events" to "Order processing events (placed, shipped, delivered)"
            ),
            "producer" to mapOf(
                "key" to "Entity ID (ensures ordering per entity)",
                "value" to "Event object (JSON)",
                "acks" to "1 (wait for leader)"
            ),
            "consumer" to mapOf(
                "group" to "reactive-tutorial-group",
                "autoOffsetReset" to "earliest",
                "manualCommit" to "true"
            )
        ))
    }
}
