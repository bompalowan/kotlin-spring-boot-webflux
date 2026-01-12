package com.tutorial.lesson.kafka.config

import org.apache.kafka.clients.consumer.ConsumerConfig
import org.apache.kafka.clients.producer.ProducerConfig
import org.apache.kafka.common.serialization.StringDeserializer
import org.apache.kafka.common.serialization.StringSerializer
import org.springframework.beans.factory.annotation.Value
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.kafka.support.serializer.JsonDeserializer
import org.springframework.kafka.support.serializer.JsonSerializer
import reactor.kafka.receiver.KafkaReceiver
import reactor.kafka.receiver.ReceiverOptions
import reactor.kafka.sender.KafkaSender
import reactor.kafka.sender.SenderOptions
import java.util.*

/**
 * Kafka configuration for reactive producer and consumer.
 * Lesson 4: Demonstrates reactive Kafka integration with Reactor Kafka.
 *
 * Key Concepts:
 * - Reactor Kafka provides non-blocking Kafka integration
 * - SenderOptions: Configure producer (serialization, acks, retries)
 * - ReceiverOptions: Configure consumer (group, offset, deserialization)
 * - Uses JSON serialization for event objects
 */
@Configuration
class KafkaConfig(

    @Value("\${spring.kafka.bootstrap-servers:localhost:9092}")
    private val bootstrapServers: String,

    @Value("\${spring.kafka.consumer.group-id:reactive-tutorial-group}")
    private val consumerGroupId: String
) {

    companion object {
        const val TASK_TOPIC = "task-events"
        const val ORDER_TOPIC = "order-events"
    }

    // ========== Producer Configuration ==========

    /**
     * Configure the Kafka sender options for producing events.
     * Uses JSON serialization for values.
     */
    @Bean
    fun senderOptions(): SenderOptions<String, Any> {
        val props = Properties()
        props[ProducerConfig.BOOTSTRAP_SERVERS_CONFIG] = bootstrapServers
        props[ProducerConfig.KEY_SERIALIZER_CLASS_CONFIG] = StringSerializer::class.java
        props[ProducerConfig.VALUE_SERIALIZER_CLASS_CONFIG] = JsonSerializer::class.java
        props[ProducerConfig.ACKS_CONFIG] = "1" // Wait for leader acknowledgment
        props[ProducerConfig.RETRIES_CONFIG] = 3 // Retry on failure

        return SenderOptions.create<String, Any>(props)
    }

    /**
     * Create the KafkaSender bean for publishing events.
     * This is a non-blocking, reactive sender.
     */
    @Bean
    fun kafkaSender(senderOptions: SenderOptions<String, Any>): KafkaSender<String, Any> {
        return KafkaSender.create(senderOptions)
    }

    // ========== Consumer Configuration ==========

    /**
     * Configure the Kafka receiver options for consuming events.
     * Uses JSON deserialization for values.
     */
    @Bean
    fun receiverOptions(): ReceiverOptions<String, Any> {
        val props = Properties()
        props[ConsumerConfig.BOOTSTRAP_SERVERS_CONFIG] = bootstrapServers
        props[ConsumerConfig.GROUP_ID_CONFIG] = consumerGroupId
        props[ConsumerConfig.KEY_DESERIALIZER_CLASS_CONFIG] = StringDeserializer::class.java
        props[ConsumerConfig.VALUE_DESERIALIZER_CLASS_CONFIG] = JsonDeserializer::class.java
        props[ConsumerConfig.AUTO_OFFSET_RESET_CONFIG] = "earliest" // Start from beginning if no offset
        props[ConsumerConfig.ENABLE_AUTO_COMMIT_CONFIG] = "false" // Manual offset acknowledgment

        // Trust all packages for JSON deserialization
        props[JsonDeserializer.TRUSTED_PACKAGES] = "*"

        val options = ReceiverOptions.create<String, Any>(props)
        // Subscribe to both topics
        return options.subscription(listOf(TASK_TOPIC, ORDER_TOPIC))
    }

    /**
     * Create the KafkaReceiver bean for consuming events.
     * This provides a non-blocking, reactive stream of events.
     */
    @Bean
    fun kafkaReceiver(receiverOptions: ReceiverOptions<String, Any>): KafkaReceiver<String, Any> {
        return KafkaReceiver.create(receiverOptions)
    }
}
