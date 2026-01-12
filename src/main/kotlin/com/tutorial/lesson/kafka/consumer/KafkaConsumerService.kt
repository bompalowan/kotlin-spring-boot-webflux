package com.tutorial.lesson.kafka.consumer

import com.tutorial.lesson.kafka.config.KafkaConfig
import com.tutorial.lesson.kafka.model.ConsumerAck
import com.tutorial.lesson.kafka.model.OrderEvent
import com.tutorial.lesson.kafka.model.TaskEvent
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import reactor.kafka.receiver.ReceiverRecord
import java.time.LocalDateTime

/**
 * Reactive Kafka consumer service.
 * Lesson 4: Demonstrates non-blocking event consumption with Reactor Kafka.
 *
 * Key Concepts:
 * - KafkaReceiver: Non-blocking consumer for reactive streams
 * - Flux<ReceiverRecord>: Infinite stream of records
 * - Manual offset acknowledgment: receiverOffset().acknowledge()
 * - Backpressure: Consumer controls rate of consumption
 */
@Service
class KafkaConsumerService(
    private val kafkaReceiver: reactor.kafka.receiver.KafkaReceiver<String, Any>
) {
    private val logger = LoggerFactory.getLogger(KafkaConsumerService::class.java)

    /**
     * Consume task events from Kafka.
     * Returns Flux<ConsumerAck> that emits an acknowledgment for each consumed event.
     *
     * Reactive pattern:
     * 1. receive() creates an infinite stream of records
     * 2. doOnNext: Process the record (log, store, etc.)
     * 3. receiverOffset().acknowledge(): Manually acknowledge (commit offset)
     * 4. map to ConsumerAck for API response
     *
     * Backpressure: Upstream pauses if we don't request more items.
     */
    fun consumeTaskEvents(): Flux<ConsumerAck> {
        return kafkaReceiver.receive()
            .filter { it.topic() == KafkaConfig.TASK_TOPIC }
            .doOnSubscribe { logger.info("[Task] Subscribed to topic: ${KafkaConfig.TASK_TOPIC}") }
            .doOnNext { record ->
                logger.info("[Task] Received: ${record.value()} from partition ${record.partition()}")
            }
            .flatMap { record ->
                processTaskEvent(record)
                    .map { processed ->
                        // Acknowledge the record (commit offset)
                        record.receiverOffset().acknowledge()
                        ConsumerAck(
                            message = "Task event processed: $processed",
                            topic = record.topic(),
                            partition = record.partition(),
                            offset = record.offset(),
                            processedAt = LocalDateTime.now()
                        )
                    }
                    .onErrorResume { error ->
                        logger.error("[Task] Error processing record: ${error.message}")
                        // Still acknowledge to move past the bad record
                        record.receiverOffset().acknowledge()
                        Mono.just(ConsumerAck(
                            message = "Error processing: ${error.message}",
                            topic = record.topic(),
                            partition = record.partition(),
                            offset = record.offset(),
                            processedAt = LocalDateTime.now()
                        ))
                    }
            }
    }

    /**
     * Consume order events from Kafka.
     * Same pattern as task events but for orders.
     */
    fun consumeOrderEvents(): Flux<ConsumerAck> {
        return kafkaReceiver.receive()
            .filter { it.topic() == KafkaConfig.ORDER_TOPIC }
            .doOnSubscribe { logger.info("[Order] Subscribed to topic: ${KafkaConfig.ORDER_TOPIC}") }
            .doOnNext { record ->
                logger.info("[Order] Received: ${record.value()} from partition ${record.partition()}")
            }
            .flatMap { record ->
                processOrderEvent(record)
                    .map { processed ->
                        record.receiverOffset().acknowledge()
                        ConsumerAck(
                            message = "Order event processed: $processed",
                            topic = record.topic(),
                            partition = record.partition(),
                            offset = record.offset(),
                            processedAt = LocalDateTime.now()
                        )
                    }
                    .onErrorResume { error ->
                        logger.error("[Order] Error processing record: ${error.message}")
                        record.receiverOffset().acknowledge()
                        Mono.just(ConsumerAck(
                            message = "Error processing: ${error.message}",
                            topic = record.topic(),
                            partition = record.partition(),
                            offset = record.offset(),
                            processedAt = LocalDateTime.now()
                        ))
                    }
            }
    }

    /**
     * Consume all events from both topics.
     * Demonstrates handling multiple event types.
     */
    fun consumeAllEvents(): Flux<ConsumerAck> {
        return kafkaReceiver.receive()
            .doOnSubscribe { logger.info("[Consumer] Subscribed to all topics") }
            .flatMap { record ->
                when (record.topic()) {
                    KafkaConfig.TASK_TOPIC -> processTaskEvent(record)
                    KafkaConfig.ORDER_TOPIC -> processOrderEvent(record)
                    else -> Mono.just("Unknown topic")
                }.map { processed ->
                    record.receiverOffset().acknowledge()
                    ConsumerAck(
                        message = "Event processed: $processed",
                        topic = record.topic(),
                        partition = record.partition(),
                        offset = record.offset(),
                        processedAt = LocalDateTime.now()
                    )
                }
                .onErrorResume { error ->
                    logger.error("[Consumer] Error: ${error.message}")
                    record.receiverOffset().acknowledge()
                    Mono.just(ConsumerAck(
                        message = "Error: ${error.message}",
                        topic = record.topic(),
                        partition = record.partition(),
                        offset = record.offset(),
                        processedAt = LocalDateTime.now()
                    ))
                }
            }
    }

    // ========== Private Processing Methods ==========

    private fun processTaskEvent(record: ReceiverRecord<String, Any>): Mono<String> {
        return Mono.fromCallable {
            val event = record.value() as TaskEvent
            logger.info("[Task] Processing: ${event.eventType} for task ${event.taskId}")
            // Simulate processing (e.g., update database, send notification)
            "Task ${event.taskId}: ${event.eventType}"
        }
    }

    private fun processOrderEvent(record: ReceiverRecord<String, Any>): Mono<String> {
        return Mono.fromCallable {
            val event = record.value() as OrderEvent
            logger.info("[Order] Processing: ${event.eventType} for order ${event.orderId}")
            // Simulate processing (e.g., inventory check, payment processing)
            "Order ${event.orderId}: ${event.eventType}"
        }
    }
}
