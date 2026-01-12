package com.tutorial.lesson.kafka.producer

import com.tutorial.lesson.kafka.config.KafkaConfig
import com.tutorial.lesson.kafka.model.OrderEvent
import com.tutorial.lesson.kafka.model.TaskEvent
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import reactor.core.publisher.Flux
import reactor.core.publisher.Mono
import reactor.kafka.sender.SenderRecord
import reactor.kafka.sender.SenderResult
import java.util.UUID

/**
 * Reactive Kafka producer service.
 * Lesson 4: Demonstrates non-blocking event publishing with Reactor Kafka.
 *
 * Key Concepts:
 * - KafkaSender: Non-blocking sender for reactive streams
 * - SenderRecord: Wraps record with metadata for correlation
 * - Returns Mono<SenderResult>: Emits result when send completes
 * - Backpressure support: Respect downstream demand
 */
@Service
class KafkaProducerService(
    private val kafkaSender: reactor.kafka.sender.KafkaSender<String, Any>
) {
    private val logger = LoggerFactory.getLogger(KafkaProducerService::class.java)

    /**
     * Publish a task event to Kafka.
     * Returns Mono<SenderResult<Void>> that completes when the message is sent.
     *
     * Reactive pattern: The send operation is non-blocking.
     * The result Mono emits when Kafka acknowledges the write.
     */
    fun sendTaskEvent(event: TaskEvent): Mono<SenderResult<Void>> {
        val correlationId = UUID.randomUUID().toString()
        logger.info("[Task] Sending event (correlation: $correlationId): ${event.eventType} for task ${event.taskId}")

        @Suppress("UNCHECKED_CAST")
        val record = SenderRecord.create(
            // ProducerRecord with topic, key (task ID), and value (event)
            org.apache.kafka.clients.producer.ProducerRecord(
                KafkaConfig.TASK_TOPIC,
                event.taskId.toString(), // Key: ensures same task goes to same partition
                event
            ),
            // Correlation metadata for tracking
            correlationId
        ) as SenderRecord<String, Any, String>

        @Suppress("UNCHECKED_CAST")
        return kafkaSender.send(Mono.just(record))
            .next()
            .doOnNext { result ->
                val recordMetadata = result.recordMetadata()
                logger.info("[Task] Event sent successfully (correlation: $correlationId) " +
                        "- Topic: ${recordMetadata.topic()}, " +
                        "Partition: ${recordMetadata.partition()}, " +
                        "Offset: ${recordMetadata.offset()}")
            }
            .doOnError { error ->
                logger.error("[Task] Failed to send event (correlation: $correlationId): ${error.message}")
            } as Mono<SenderResult<Void>>
    }

    /**
     * Publish an order event to Kafka.
     * Returns Mono<SenderResult<Void>> that completes when the message is sent.
     *
     * Same pattern as task events but for a different topic.
     */
    fun sendOrderEvent(event: OrderEvent): Mono<SenderResult<Void>> {
        val correlationId = UUID.randomUUID().toString()
        logger.info("[Order] Sending event (correlation: $correlationId): ${event.eventType} for order ${event.orderId}")

        @Suppress("UNCHECKED_CAST")
        val record = SenderRecord.create(
            org.apache.kafka.clients.producer.ProducerRecord(
                KafkaConfig.ORDER_TOPIC,
                event.orderId, // Key: ensures same order goes to same partition
                event
            ),
            correlationId
        ) as SenderRecord<String, Any, String>

        @Suppress("UNCHECKED_CAST")
        return kafkaSender.send(Mono.just(record))
            .next()
            .doOnNext { result ->
                val recordMetadata = result.recordMetadata()
                logger.info("[Order] Event sent successfully (correlation: $correlationId) " +
                        "- Topic: ${recordMetadata.topic()}, " +
                        "Partition: ${recordMetadata.partition()}, " +
                        "Offset: ${recordMetadata.offset()}")
            }
            .doOnError { error ->
                logger.error("[Order] Failed to send event (correlation: $correlationId): ${error.message}")
            } as Mono<SenderResult<Void>>
    }

    /**
     * Send multiple events in batch.
     * Demonstrates sending multiple records efficiently.
     */
    fun sendBatchTaskEvents(events: List<TaskEvent>): Mono<List<SenderResult<Void>>> {
        logger.info("[Task] Sending batch of ${events.size} events")

        @Suppress("UNCHECKED_CAST")
        val records = events.mapIndexed { index, event ->
            val correlationId = "batch-${UUID.randomUUID()}-$index"
            SenderRecord.create(
                org.apache.kafka.clients.producer.ProducerRecord(
                    KafkaConfig.TASK_TOPIC,
                    event.taskId.toString(),
                    event
                ),
                correlationId
            ) as SenderRecord<String, Any, String>
        }

        @Suppress("UNCHECKED_CAST")
        return kafkaSender.send(Flux.fromIterable(records))
            .collectList()
            .doOnNext { results ->
                val successful = results.count { it.exception() == null }
                logger.info("[Task] Batch sent: $successful/${results.size} successful")
            } as Mono<List<SenderResult<Void>>>
    }
}
